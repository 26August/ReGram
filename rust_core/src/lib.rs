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
    let _ = conn.execute_batch("ALTER TABLE messages ADD COLUMN deleted_at INTEGER NOT NULL DEFAULT 0");
    let _ = conn.execute_batch("ALTER TABLE edit_history ADD COLUMN edit_date INTEGER NOT NULL DEFAULT 0");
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
    edit_date: jint,
) {
    let text = match jstring_to_string(&mut env, &text) {
        Some(t) => t,
        None => return,
    };
    if dialog_id == 0 || message_id <= 0 {
        return;
    }
    let stamp = if edit_date != 0 { edit_date } else { date };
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
                     (dialog_id, message_id, original_text, current_text, deleted, deleted_at, created_at) \
                     VALUES (?1, ?2, ?3, ?3, 0, 0, ?4)",
                    params![dialog_id, message_id, text, date],
                );
                let _ = conn.execute(
                    "INSERT INTO edit_history (dialog_id, message_id, text, edit_date) \
                     VALUES (?1, ?2, ?3, ?4)",
                    params![dialog_id, message_id, text, stamp],
                );
            }
            Some(current) => {
                if current != text {
                    let _ = conn.execute(
                        "UPDATE messages SET current_text = ?3, deleted = 0, deleted_at = 0 \
                         WHERE dialog_id = ?1 AND message_id = ?2",
                        params![dialog_id, message_id, text],
                    );
                    let _ = conn.execute(
                        "INSERT INTO edit_history (dialog_id, message_id, text, edit_date) \
                         VALUES (?1, ?2, ?3, ?4)",
                        params![dialog_id, message_id, text, stamp],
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
            "UPDATE messages SET deleted = 1, \
             deleted_at = CASE WHEN deleted_at = 0 THEN CAST(strftime('%s','now') AS INTEGER) * 1000 ELSE deleted_at END \
             WHERE dialog_id = ?1 AND message_id = ?2",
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

fn json_escape(value: &str) -> String {
    let mut out = String::with_capacity(value.len() + 8);
    for c in value.chars() {
        match c {
            '"' => out.push_str("\\\""),
            '\\' => out.push_str("\\\\"),
            '\n' => out.push_str("\\n"),
            '\r' => out.push_str("\\r"),
            '\t' => out.push_str("\\t"),
            c if (c as u32) < 32 => out.push_str(&format!("\\u{:04x}", c as u32)),
            c => out.push(c),
        }
    }
    out
}

fn build_archive_json(conn: &Connection, query: &str, dialog_id: i64) -> String {
    let like = format!("%{}%", query);
    let mut items: Vec<String> = Vec::new();
    if let Ok(mut stmt) = conn.prepare(
        "SELECT dialog_id, message_id, COALESCE(current_text, original_text, ''), created_at, deleted_at \
         FROM messages WHERE deleted = 1 AND (?1 = 0 OR dialog_id = ?1) AND (?2 = '' OR current_text LIKE ?3) \
         ORDER BY deleted_at DESC, message_id DESC",
    ) {
        if let Ok(rows) = stmt.query_map(params![dialog_id, query, like], |row| {
            Ok((
                row.get::<_, i64>(0)?,
                row.get::<_, i64>(1)?,
                row.get::<_, String>(2)?,
                row.get::<_, i64>(3)?,
                row.get::<_, i64>(4)?,
            ))
        }) {
            for row in rows.flatten() {
                items.push(format!(
                    "{{\"type\":\"deleted\",\"dialog_id\":{},\"message_id\":{},\"edit_id\":0,\"text\":\"{}\",\"date\":{},\"deleted_at\":{}}}",
                    row.0,
                    row.1,
                    json_escape(&row.2),
                    row.3,
                    row.4
                ));
            }
        }
    }
    if let Ok(mut stmt) = conn.prepare(
        "SELECT eh.id, eh.dialog_id, eh.message_id, COALESCE(eh.text, ''), eh.edit_date \
         FROM edit_history eh WHERE (?1 = 0 OR eh.dialog_id = ?1) AND (?2 = '' OR eh.text LIKE ?3) \
         AND (SELECT COUNT(*) FROM edit_history e2 WHERE e2.dialog_id = eh.dialog_id AND e2.message_id = eh.message_id) > 1 \
         ORDER BY eh.edit_date DESC, eh.id DESC",
    ) {
        if let Ok(rows) = stmt.query_map(params![dialog_id, query, like], |row| {
            Ok((
                row.get::<_, i64>(0)?,
                row.get::<_, i64>(1)?,
                row.get::<_, i64>(2)?,
                row.get::<_, String>(3)?,
                row.get::<_, i64>(4)?,
            ))
        }) {
            for row in rows.flatten() {
                items.push(format!(
                    "{{\"type\":\"edit\",\"dialog_id\":{},\"message_id\":{},\"edit_id\":{},\"text\":\"{}\",\"date\":{},\"deleted_at\":0}}",
                    row.1,
                    row.2,
                    row.0,
                    json_escape(&row.3),
                    row.4
                ));
            }
        }
    }
    format!("[{}]", items.join(","))
}

#[no_mangle]
pub extern "system" fn Java_org_telegram_messenger_ReGramStore_nativeListArchive(
    mut env: JNIEnv,
    _class: JClass,
    query: JString,
    dialog_id: jlong,
) -> jstring {
    let query = jstring_to_string(&mut env, &query).unwrap_or_default();
    let json = with_db("[]".to_string(), |conn| build_archive_json(conn, &query, dialog_id));
    new_jstring(&mut env, &json)
}

#[no_mangle]
pub extern "system" fn Java_org_telegram_messenger_ReGramStore_nativeGetEdits(
    mut env: JNIEnv,
    _class: JClass,
    dialog_id: jlong,
    message_id: jint,
) -> jstring {
    let json = with_db("[]".to_string(), |conn| {
        let mut items: Vec<String> = Vec::new();
        if let Ok(mut stmt) = conn.prepare(
            "SELECT id, COALESCE(text, ''), edit_date FROM edit_history \
             WHERE dialog_id = ?1 AND message_id = ?2 ORDER BY edit_date ASC, id ASC",
        ) {
            if let Ok(rows) = stmt.query_map(params![dialog_id, message_id], |row| {
                Ok((
                    row.get::<_, i64>(0)?,
                    row.get::<_, String>(1)?,
                    row.get::<_, i64>(2)?,
                ))
            }) {
                for row in rows.flatten() {
                    items.push(format!(
                        "{{\"id\":{},\"text\":\"{}\",\"date\":{}}}",
                        row.0,
                        json_escape(&row.1),
                        row.2
                    ));
                }
            }
        }
        format!("[{}]", items.join(","))
    });
    new_jstring(&mut env, &json)
}

#[no_mangle]
pub extern "system" fn Java_org_telegram_messenger_ReGramStore_nativeDeleteDeleted(
    _env: JNIEnv,
    _class: JClass,
    dialog_id: jlong,
    message_id: jint,
) {
    with_db((), |conn| {
        let _ = conn.execute(
            "DELETE FROM messages WHERE dialog_id = ?1 AND message_id = ?2 AND deleted = 1",
            params![dialog_id, message_id],
        );
    });
}

#[no_mangle]
pub extern "system" fn Java_org_telegram_messenger_ReGramStore_nativeDeleteEdit(
    _env: JNIEnv,
    _class: JClass,
    edit_id: jlong,
) {
    with_db((), |conn| {
        let _ = conn.execute("DELETE FROM edit_history WHERE id = ?1", params![edit_id]);
    });
}

#[no_mangle]
pub extern "system" fn Java_org_telegram_messenger_ReGramStore_nativePruneOlderThan(
    _env: JNIEnv,
    _class: JClass,
    cutoff_ms: jlong,
) {
    if cutoff_ms <= 0 {
        return;
    }
    with_db((), |conn| {
        let _ = conn.execute(
            "DELETE FROM messages WHERE deleted = 1 AND deleted_at > 0 AND deleted_at < ?1",
            params![cutoff_ms],
        );
        let _ = conn.execute(
            "DELETE FROM edit_history WHERE edit_date > 0 AND edit_date * 1000 < ?1",
            params![cutoff_ms],
        );
    });
}

#[no_mangle]
pub extern "system" fn Java_org_telegram_messenger_ReGramStore_nativeExportArchive(
    mut env: JNIEnv,
    _class: JClass,
) -> jstring {
    let json = with_db("[]".to_string(), |conn| build_archive_json(conn, "", 0));
    new_jstring(&mut env, &json)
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
