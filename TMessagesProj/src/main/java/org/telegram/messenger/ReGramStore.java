package org.telegram.messenger;

import android.content.Context;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

/** Java bridge to rust_core (rusqlite + regex) with safe fallbacks. */
public final class ReGramStore {

    private static boolean nativeLoaded;
    private static boolean initialized;
    private static String cachedPattern = "";
    private static final Map<String, Pattern> patternCache = new HashMap<>();

    static {
        try {
            System.loadLibrary("regram_core");
            nativeLoaded = true;
        } catch (Throwable ignore) {
            nativeLoaded = false;
        }
    }

    private ReGramStore() {
    }

    private static native boolean nativeInit(String path);
    private static native void nativeRecord(long dialogId, int messageId, String text, int date, int editDate);
    private static native void nativeMarkDeleted(long dialogId, int messageId);
    private static native boolean nativeIsDeleted(long dialogId, int messageId);
    private static native String nativeGetOriginal(long dialogId, int messageId);
    private static native String nativeListArchive(String query, long dialogId);
    private static native String nativeGetEdits(long dialogId, int messageId);
    private static native void nativeDeleteDeleted(long dialogId, int messageId);
    private static native void nativeDeleteEdit(long editId);
    private static native void nativePruneOlderThan(long cutoffMs);
    private static native String nativeExportArchive();
    private static native void nativeSetRegex(String pattern);
    private static native boolean nativeMatches(String text);

    private static synchronized boolean ensureInit() {
        if (initialized) {
            return nativeLoaded;
        }
        initialized = true;
        if (!nativeLoaded) {
            return false;
        }
        Context ctx = ApplicationLoader.applicationContext;
        if (ctx == null) {
            initialized = false;
            return false;
        }
        try {
            String path = ctx.getFilesDir().getAbsolutePath() + "/regram_core.db";
            nativeLoaded = nativeInit(path);
            if (nativeLoaded) {
                maybePrune();
            }
        } catch (Throwable ignore) {
            nativeLoaded = false;
        }
        return nativeLoaded;
    }

    private static void maybePrune() {
        int days = ReGramConfig.getArchiveTtlDays();
        if (days > 0) {
            try {
                nativePruneOlderThan(System.currentTimeMillis() - days * 86400000L);
            } catch (Throwable ignore) {
            }
        }
    }

    public static void pruneByTtl() {
        if (ensureInit()) {
            maybePrune();
        }
    }

    public static String listArchive(String query, long dialogId) {
        if (!ensureInit()) return "[]";
        try {
            return nativeListArchive(query == null ? "" : query, dialogId);
        } catch (Throwable ignore) {
            return "[]";
        }
    }

    public static String exportArchive() {
        if (!ensureInit()) return "[]";
        try {
            return nativeExportArchive();
        } catch (Throwable ignore) {
            return "[]";
        }
    }

    public static String getEdits(long dialogId, int messageId) {
        if (!ensureInit()) return "[]";
        try {
            return nativeGetEdits(dialogId, messageId);
        } catch (Throwable ignore) {
            return "[]";
        }
    }

    public static void deleteDeleted(long dialogId, int messageId) {
        if (!ensureInit()) return;
        try {
            nativeDeleteDeleted(dialogId, messageId);
        } catch (Throwable ignore) {
        }
    }

    public static void deleteEdit(long editId) {
        if (!ensureInit()) return;
        try {
            nativeDeleteEdit(editId);
        } catch (Throwable ignore) {
        }
    }

    public static void recordMessage(long dialogId, int messageId, String text, int date) {
        recordMessage(dialogId, messageId, text, date, 0);
    }

    public static void recordMessage(long dialogId, int messageId, String text, int date, int editDate) {
        if (!ensureInit() || text == null) {
            return;
        }
        try {
            nativeRecord(dialogId, messageId, text, date, editDate);
        } catch (Throwable ignore) {
        }
    }

    public static void markDeleted(long dialogId, int messageId) {
        if (!ensureInit()) {
            return;
        }
        try {
            nativeMarkDeleted(dialogId, messageId);
        } catch (Throwable ignore) {
        }
    }

    public static boolean isDeleted(long dialogId, int messageId) {
        if (!ensureInit()) {
            return false;
        }
        try {
            return nativeIsDeleted(dialogId, messageId);
        } catch (Throwable ignore) {
            return false;
        }
    }

    public static String getOriginal(long dialogId, int messageId) {
        if (!ensureInit()) {
            return null;
        }
        try {
            return nativeGetOriginal(dialogId, messageId);
        } catch (Throwable ignore) {
            return null;
        }
    }

    public static boolean matchesRegex(String text) {
        if (text == null || !ReGramConfig.isRegexFilterEnabled()) {
            return false;
        }
        String pattern = ReGramConfig.getRegexPattern();
        if (pattern == null || pattern.isEmpty()) {
            return false;
        }
        if (ensureInit()) {
            try {
                if (!pattern.equals(cachedPattern)) {
                    nativeSetRegex(pattern);
                    cachedPattern = pattern;
                }
                return nativeMatches(text);
            } catch (Throwable ignore) {
            }
        }
        try {
            Pattern compiled = patternCache.get(pattern);
            if (compiled == null) {
                compiled = Pattern.compile(pattern);
                patternCache.put(pattern, compiled);
            }
            return compiled.matcher(text).find();
        } catch (Throwable ignore) {
            return false;
        }
    }
}
