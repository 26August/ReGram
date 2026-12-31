package org.telegram.messenger;

import android.content.Context;
import android.content.SharedPreferences;

/** Central store for ReGram client modifications ("regram_config"). */
public final class ReGramConfig {

    private static final String PREFS_NAME = "regram_config";
    private static SharedPreferences prefs;

    public static final String DOUBLE_TAP_REACTION = "reaction";
    public static final String DOUBLE_TAP_REPLY = "reply";
    public static final String DOUBLE_TAP_COPY = "copy";
    public static final String DOUBLE_TAP_FORWARD = "forward";

    private ReGramConfig() {
    }

    private static SharedPreferences prefs() {
        Context ctx = ApplicationLoader.applicationContext;
        if (prefs == null && ctx != null) {
            prefs = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        }
        return prefs;
    }

    private static boolean getBool(String key) {
        SharedPreferences p = prefs();
        return p != null && p.getBoolean(key, false);
    }

    private static void setBool(String key, boolean value) {
        SharedPreferences p = prefs();
        if (p != null) {
            p.edit().putBoolean(key, value).apply();
        }
    }

    public static boolean isGhostMode() { return getBool("ghost_mode"); }
    public static void setGhostMode(boolean v) { setBool("ghost_mode", v); }

    public static boolean isSendOffline() { return getBool("send_offline"); }
    public static void setSendOffline(boolean v) { setBool("send_offline", v); }

    public static boolean isReadOnInteract() { return getBool("read_on_interact"); }
    public static void setReadOnInteract(boolean v) { setBool("read_on_interact", v); }

    public static boolean isSaveRestrictedContent() { return getBool("save_restricted_content"); }
    public static void setSaveRestrictedContent(boolean v) { setBool("save_restricted_content", v); }

    public static boolean isHideSponsored() { return getBool("hide_sponsored"); }
    public static void setHideSponsored(boolean v) { setBool("hide_sponsored", v); }

    public static boolean isShowIds() { return getBool("show_ids"); }
    public static void setShowIds(boolean v) { setBool("show_ids", v); }

    public static boolean isSpeedBoost() { return getBool("speed_boost"); }
    public static void setSpeedBoost(boolean v) { setBool("speed_boost", v); }

    public static boolean isForwardWithoutQuote() { return getBool("forward_without_quote"); }
    public static void setForwardWithoutQuote(boolean v) { setBool("forward_without_quote", v); }

    public static boolean isHideStories() { return getBool("hide_stories"); }
    public static void setHideStories(boolean v) { setBool("hide_stories", v); }

    public static boolean isHideGiftEmojiStatus() { return getBool("hide_gift_emoji_status"); }
    public static void setHideGiftEmojiStatus(boolean v) { setBool("hide_gift_emoji_status", v); }

    public static boolean isAntiDelete() { return getBool("anti_delete"); }
    public static void setAntiDelete(boolean v) { setBool("anti_delete", v); }

    public static boolean isEditHistory() { return getBool("edit_history"); }
    public static void setEditHistory(boolean v) { setBool("edit_history", v); }

    public static boolean isRegexFilterEnabled() { return getBool("regex_filter_enabled"); }
    public static void setRegexFilterEnabled(boolean v) { setBool("regex_filter_enabled", v); }

    public static String getDoubleTapAction() {
        SharedPreferences p = prefs();
        return p != null ? p.getString("double_tap_action", DOUBLE_TAP_REACTION) : DOUBLE_TAP_REACTION;
    }

    public static void setDoubleTapAction(String value) {
        SharedPreferences p = prefs();
        if (p != null) {
            p.edit().putString("double_tap_action", value).apply();
        }
    }

    public static String getRegexPattern() {
        SharedPreferences p = prefs();
        return p != null ? p.getString("regex_pattern", "") : "";
    }

    public static void setRegexPattern(String value) {
        SharedPreferences p = prefs();
        if (p != null) {
            p.edit().putString("regex_pattern", value == null ? "" : value).apply();
        }
    }
}
