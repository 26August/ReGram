package org.telegram.messenger;

public class LanguageDetector {
    public interface StringCallback {
        void run(String str);
    }
    public interface ExceptionCallback {
        void run(Exception e);
    }

    public static boolean hasSupport() {
        return true;
    }

    public static void detectLanguage(String text, StringCallback onSuccess, ExceptionCallback onFail) {
        detectLanguage(text, onSuccess, onFail, false);
    }

    // ponytail: script-range heuristic replaces ML Kit language-id; upgrade to a real FLOSS detector if needed.
    public static void detectLanguage(String text, StringCallback onSuccess, ExceptionCallback onFail, boolean initializeFirst) {
        try {
            String result = detectByScript(text);
            if (onSuccess != null) {
                onSuccess.run(result);
            }
        } catch (Exception e) {
            if (onFail != null) {
                onFail.run(e);
            }
            FileLog.e(e);
        }
    }

    private static String detectByScript(String text) {
        if (text == null || text.trim().isEmpty()) {
            return "und";
        }
        int cyrillic = 0, arabic = 0, hebrew = 0, cjk = 0, hiragana = 0, hangul = 0, thai = 0, devanagari = 0, latin = 0;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c >= 0x0400 && c <= 0x04FF) cyrillic++;
            else if (c >= 0x0600 && c <= 0x06FF) arabic++;
            else if (c >= 0x0590 && c <= 0x05FF) hebrew++;
            else if (c >= 0x3040 && c <= 0x309F) hiragana++;
            else if (c >= 0x30A0 && c <= 0x30FF) hiragana++;
            else if (c >= 0x4E00 && c <= 0x9FFF) cjk++;
            else if (c >= 0xAC00 && c <= 0xD7AF) hangul++;
            else if (c >= 0x0E00 && c <= 0x0E7F) thai++;
            else if (c >= 0x0900 && c <= 0x097F) devanagari++;
            else if ((c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z') || (c >= 0x00C0 && c <= 0x024F)) latin++;
        }
        int max = Math.max(Math.max(Math.max(cyrillic, arabic), Math.max(hebrew, cjk)), Math.max(Math.max(hiragana, hangul), Math.max(Math.max(thai, devanagari), latin)));
        if (max == 0) return "und";
        if (max == cyrillic) return "ru";
        if (max == arabic) return "ar";
        if (max == hebrew) return "iw";
        if (max == hiragana) return "ja";
        if (max == cjk) return "zh";
        if (max == hangul) return "ko";
        if (max == thai) return "th";
        if (max == devanagari) return "hi";
        return "en";
    }
}