//! ReGram local core: anti-delete/edit-history store (SQLite) and regex filter.

use std::sync::{Mutex, OnceLock};

use jni::objects::{JClass, JString};
use jni::sys::{jboolean, jint, jlong, jstring, JNI_FALSE, JNI_TRUE};
use jni::JNIEnv;
use regex::Regex;
use rusqlite::{params, Connection, OptionalExtension};

uniffi::setup_scaffolding!();

static DB: OnceLock<Mutex<Option<Connection>>> = OnceLock::new();
struct RegexSlot {
    pattern: String,
    regex: Option<Regex>,
}
static PATTERN: OnceLock<Mutex<RegexSlot>> = OnceLock::new();

fn db() -> &'static Mutex<Option<Connection>> {
    DB.get_or_init(|| Mutex::new(None))
}

fn current_pattern() -> &'static Mutex<RegexSlot> {
    PATTERN.get_or_init(|| {
        Mutex::new(RegexSlot {
            pattern: String::new(),
            regex: None,
        })
    })
}

fn with_db<T>(fallback: T, f: impl FnOnce(&Connection) -> T) -> T {
    let guard = match db().lock() {
        Ok(g) => g,
        Err(e) => e.into_inner(),
    };
    match guard.as_ref() {
        Some(conn) => f(conn),
        None => fallback,
    }
}

fn jstring_to_string(env: &mut JNIEnv, input: &JString) -> Option<String> {
    env.get_string(input).ok().map(|s| s.into())
}

fn new_jstring(env: &mut JNIEnv, value: &str) -> jstring {
    match env.new_string(value) {
        Ok(s) => s.into_raw(),
        Err(_) => std::ptr::null_mut(),
    }
}

#[no_mangle]
pub extern "system" fn Java_org_telegram_messenger_ReGramStore_nativeInit(
    mut env: JNIEnv,
    _class: JClass,
    path: JString,
) -> jboolean {
    let path = match jstring_to_string(&mut env, &path) {
        Some(p) => p,
        None => return JNI_FALSE,
    };
    let conn = match Connection::open(&path) {
        Ok(c) => c,
        Err(_) => return JNI_FALSE,
    };
    let schema = "
        CREATE TABLE IF NOT EXISTS messages (
            dialog_id INTEGER NOT NULL,
            message_id INTEGER NOT NULL,
            original_text TEXT,
            current_text TEXT,
            deleted INTEGER NOT NULL DEFAULT 0,
            created_at INTEGER NOT NULL DEFAULT 0,
            PRIMARY KEY (dialog_id, message_id)
        );
        CREATE TABLE IF NOT EXISTS edit_history (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            dialog_id INTEGER NOT NULL,
            message_id INTEGER NOT NULL,
            text TEXT,
            edit_date INTEGER NOT NULL DEFAULT 0
        );
        CREATE INDEX IF NOT EXISTS idx_edit_history_msg
            ON edit_history (dialog_id, message_id);
    ";
    if conn.execute_batch(schema).is_err() {
        return JNI_FALSE;
    }
    let mut guard = match db().lock() {
        Ok(g) => g,
        Err(e) => e.into_inner(),
    };
    *guard = Some(conn);
    JNI_TRUE
}

#[no_mangle]
pub extern "system" fn Java_org_telegram_messenger_ReGramStore_nativeRecord(
    mut env: JNIEnv,
    _class: JClass,
    dialog_id: jlong,
    message_id: jint,
    text: JString,
    date: jint,
) {
    let text = match jstring_to_string(&mut env, &text) {
        Some(t) => t,
        None => return,
    };
    if dialog_id == 0 || message_id <= 0 {
        return;
    }
    with_db((), |conn| {
        let existing: Option<String> = conn
            .query_row(
                "SELECT current_text FROM messages WHERE dialog_id = ?1 AND message_id = ?2",
                params![dialog_id, message_id],
                |row| row.get(0),
            )
            .optional()
            .unwrap_or(None);
        match existing {
            None => {
                let _ = conn.execute(
                    "INSERT OR REPLACE INTO messages \
                     (dialog_id, message_id, original_text, current_text, deleted, created_at) \
                     VALUES (?1, ?2, ?3, ?3, 0, ?4)",
                    params![dialog_id, message_id, text, date],
                );
                let _ = conn.execute(
                    "INSERT INTO edit_history (dialog_id, message_id, text, edit_date) \
                     VALUES (?1, ?2, ?3, ?4)",
                    params![dialog_id, message_id, text, date],
                );
            }
            Some(current) => {
                if current != text {
                    let _ = conn.execute(
                        "UPDATE messages SET current_text = ?3, deleted = 0 \
                         WHERE dialog_id = ?1 AND message_id = ?2",
                        params![dialog_id, message_id, text],
                    );
                    let _ = conn.execute(
                        "INSERT INTO edit_history (dialog_id, message_id, text, edit_date) \
                         VALUES (?1, ?2, ?3, ?4)",
                        params![dialog_id, message_id, text, date],
                    );
                }
            }
        }
    });
}

#[no_mangle]
pub extern "system" fn Java_org_telegram_messenger_ReGramStore_nativeMarkDeleted(
    _env: JNIEnv,
    _class: JClass,
    dialog_id: jlong,
    message_id: jint,
) {
    if dialog_id == 0 || message_id <= 0 {
        return;
    }
    with_db((), |conn| {
        let _ = conn.execute(
            "UPDATE messages SET deleted = 1 WHERE dialog_id = ?1 AND message_id = ?2",
            params![dialog_id, message_id],
        );
    });
}

#[no_mangle]
pub extern "system" fn Java_org_telegram_messenger_ReGramStore_nativeIsDeleted(
    _env: JNIEnv,
    _class: JClass,
    dialog_id: jlong,
    message_id: jint,
) -> jboolean {
    let deleted = with_db(false, |conn| {
        conn.query_row(
            "SELECT deleted FROM messages WHERE dialog_id = ?1 AND message_id = ?2",
            params![dialog_id, message_id],
            |row| row.get::<_, i64>(0),
        )
        .optional()
        .unwrap_or(None)
        .map(|v| v != 0)
        .unwrap_or(false)
    });
    if deleted {
        JNI_TRUE
    } else {
        JNI_FALSE
    }
}

#[no_mangle]
pub extern "system" fn Java_org_telegram_messenger_ReGramStore_nativeGetOriginal(
    mut env: JNIEnv,
    _class: JClass,
    dialog_id: jlong,
    message_id: jint,
) -> jstring {
    let text: Option<String> = with_db(None, |conn| {
        conn.query_row(
            "SELECT original_text FROM messages WHERE dialog_id = ?1 AND message_id = ?2",
            params![dialog_id, message_id],
            |row| row.get(0),
        )
        .optional()
        .unwrap_or(None)
    });
    match text {
        Some(t) => new_jstring(&mut env, &t),
        None => std::ptr::null_mut(),
    }
}

#[no_mangle]
pub extern "system" fn Java_org_telegram_messenger_ReGramStore_nativeSetRegex(
    mut env: JNIEnv,
    _class: JClass,
    pattern: JString,
) {
    let value = jstring_to_string(&mut env, &pattern).unwrap_or_default();
    let mut guard = match current_pattern().lock() {
        Ok(g) => g,
        Err(e) => e.into_inner(),
    };
    guard.regex = if value.is_empty() { None } else { Regex::new(&value).ok() };
    guard.pattern = value;
}

#[no_mangle]
pub extern "system" fn Java_org_telegram_messenger_ReGramStore_nativeMatches(
    mut env: JNIEnv,
    _class: JClass,
    text: JString,
) -> jboolean {
    let text = match jstring_to_string(&mut env, &text) {
        Some(t) => t,
        None => return JNI_FALSE,
    };
    let guard = match current_pattern().lock() {
        Ok(g) => g,
        Err(e) => e.into_inner(),
    };
    if guard.pattern.is_empty() {
        return JNI_FALSE;
    }
    match &guard.regex {
        Some(re) => {
            if re.is_match(&text) {
                JNI_TRUE
            } else {
                JNI_FALSE
            }
        }
        None => JNI_FALSE,
    }
}

#[uniffi::export]
pub fn regex_matches(pattern: &str, text: &str) -> bool {
    Regex::new(pattern).map(|re| re.is_match(text)).unwrap_or(false)
}
