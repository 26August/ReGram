package org.telegram.messenger;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;

/** Central store for ReGram client modifications ("regram_config"). */
public final class ReGramConfig {

    private static final String PREFS_NAME = "regram_config";
    private static SharedPreferences prefs;

    public static final String DOUBLE_TAP_REACTION = "reaction";
    public static final String DOUBLE_TAP_REPLY = "reply";
    public static final String DOUBLE_TAP_COPY = "copy";
    public static final String DOUBLE_TAP_FORWARD = "forward";

    private static final String ANONYMOUS_IMAGE_EXTENSIONS = "|jpg|jpeg|png|webp|heic|heif|avif|gif|bmp|tif|tiff|dng|raw|arw|cr2|cr3|nef|orf|rw2|";
    private static final String ANONYMOUS_VIDEO_EXTENSIONS = "|mp4|m4v|mov|mkv|webm|avi|3gp|3g2|flv|wmv|mts|m2ts|mpeg|mpg|";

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
        return getBool(key, false);
    }

    private static boolean getBool(String key, boolean def) {
        SharedPreferences p = prefs();
        return p != null && p.getBoolean(key, def);
    }

    private static void setBool(String key, boolean value) {
        SharedPreferences p = prefs();
        if (p != null) {
            p.edit().putBoolean(key, value).apply();
        }
    }

    public static boolean isGhostMode() { return getBool("ghost_mode"); }
    public static void setGhostMode(boolean v) { setBool("ghost_mode", v); }

    public static boolean isGhostHideRead() { return getBool("ghost_hide_read", true); }
    public static void setGhostHideRead(boolean v) { setBool("ghost_hide_read", v); }

    public static boolean isGhostHideTyping() { return getBool("ghost_hide_typing", true); }
    public static void setGhostHideTyping(boolean v) { setBool("ghost_hide_typing", v); }

    public static boolean isGhostHideOnline() { return getBool("ghost_hide_online", true); }
    public static void setGhostHideOnline(boolean v) { setBool("ghost_hide_online", v); }

    public static boolean isGhostHideStoryViews() { return getBool("ghost_hide_story_views", true); }
    public static void setGhostHideStoryViews(boolean v) { setBool("ghost_hide_story_views", v); }

    public static boolean isGhostHidePostViews() { return getBool("ghost_hide_post_views", true); }
    public static void setGhostHidePostViews(boolean v) { setBool("ghost_hide_post_views", v); }

    public static boolean hasGhostChatOverrides() {
        return !getString("ghost_chat_overrides", "").isEmpty();
    }

    public static int getGhostOverride(long dialogId, int kind) {
        if (dialogId == 0) return 0;
        String all = getString("ghost_chat_overrides", "");
        String prefix = dialogId + ":";
        for (String token : all.split(";")) {
            if (token.startsWith(prefix)) {
                String[] parts = token.split(":");
                if (parts.length >= 2 + kind) {
                    try {
                        return Integer.parseInt(parts[1 + kind]);
                    } catch (Throwable ignore) {
                    }
                }
            }
        }
        return 0;
    }

    public static void setGhostOverride(long dialogId, int kind, int state) {
        if (dialogId == 0) return;
        String old = getString("ghost_chat_overrides", "");
        String prefix = dialogId + ":";
        int[] states = new int[]{0, 0, 0, 0, 0};
        StringBuilder out = new StringBuilder();
        for (String token : old.split(";")) {
            if (token.isEmpty()) continue;
            if (token.startsWith(prefix)) {
                String[] parts = token.split(":");
                for (int i = 0; i < 5 && i + 1 < parts.length; i++) {
                    try { states[i] = Integer.parseInt(parts[i + 1]); } catch (Throwable ignore) {}
                }
            } else {
                if (out.length() > 0) out.append(';');
                out.append(token);
            }
        }
        if (kind >= 0 && kind < states.length) states[kind] = state;
        boolean any = false;
        for (int s : states) if (s != 0) any = true;
        if (any) {
            if (out.length() > 0) out.append(';');
            out.append(dialogId);
            for (int s : states) out.append(':').append(s);
        }
        setString("ghost_chat_overrides", out.toString());
    }

    private static String getString(String key, String def) {
        SharedPreferences p = prefs();
        return p != null ? p.getString(key, def) : def;
    }

    private static void setString(String key, String value) {
        SharedPreferences p = prefs();
        if (p != null) {
            p.edit().putString(key, value).apply();
        }
    }

    public static int getArchiveTtlDays() {
        SharedPreferences p = prefs();
        return p != null ? p.getInt("archive_ttl_days", 0) : 0;
    }

    public static void setArchiveTtlDays(int days) {
        SharedPreferences p = prefs();
        if (p != null) {
            p.edit().putInt("archive_ttl_days", days).apply();
        }
    }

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

    public static boolean isHideProfileGifts() { return getBool("hide_profile_gifts"); }
    public static void setHideProfileGifts(boolean v) { setBool("hide_profile_gifts", v); }

    public static boolean isHidePremiumNoise() { return getBool("hide_premium_noise"); }
    public static void setHidePremiumNoise(boolean v) { setBool("hide_premium_noise", v); }

    public static boolean isHideBannersPrompts() { return getBool("hide_banners_prompts"); }
    public static void setHideBannersPrompts(boolean v) { setBool("hide_banners_prompts", v); }

    public static boolean isHideRecentLauncher() { return getBool("hide_recent_launcher"); }
    public static void setHideRecentLauncher(boolean v) { setBool("hide_recent_launcher", v); }

    public static boolean isAntiDelete() { return getBool("anti_delete"); }
    public static void setAntiDelete(boolean v) { setBool("anti_delete", v); }

    public static boolean isEditHistory() { return getBool("edit_history"); }
    public static void setEditHistory(boolean v) { setBool("edit_history", v); }

    public static boolean isRegexFilterEnabled() { return getBool("regex_filter_enabled"); }
    public static void setRegexFilterEnabled(boolean v) { setBool("regex_filter_enabled", v); }

    public static boolean isHideLastMessagePreview() { return getBool("hide_last_message_preview"); }
    public static void setHideLastMessagePreview(boolean v) { setBool("hide_last_message_preview", v); }

    public static boolean isHideChannelShareButton() { return getBool("hide_channel_share_button"); }
    public static void setHideChannelShareButton(boolean v) { setBool("hide_channel_share_button", v); }

    public static boolean isHideStoryAvatars() { return getBool("hide_story_avatars"); }
    public static void setHideStoryAvatars(boolean v) { setBool("hide_story_avatars", v); }

    public static boolean isIncognitoKeyboard() { return getBool("incognito_keyboard"); }
    public static void setIncognitoKeyboard(boolean v) { setBool("incognito_keyboard", v); }

    public static boolean isAnonymousFileNames() { return getBool("anonymous_file_names"); }
    public static void setAnonymousFileNames(boolean v) { setBool("anonymous_file_names", v); }

    public static String resolveAnonymousFileName(String extL, boolean forceDocument) {
        if (!isAnonymousFileNames() || extL == null || extL.isEmpty()) {
            return null;
        }
        if (!forceDocument && ("gif".equals(extL) || "webp".equals(extL))) {
            return null;
        }
        if (ANONYMOUS_IMAGE_EXTENSIONS.contains("|" + extL + "|")) {
            return "photo." + extL;
        }
        if (ANONYMOUS_VIDEO_EXTENSIONS.contains("|" + extL + "|")) {
            return "video." + extL;
        }
        return null;
    }

    public static boolean isHideRecentsPreview() { return getBool("hide_recents_preview"); }
    public static void setHideRecentsPreview(boolean v) { setBool("hide_recents_preview", v); }

    public static void syncRecents(Activity activity) {
        if (Build.VERSION.SDK_INT >= 33 && activity != null) {
            activity.setRecentsScreenshotEnabled(!isHideRecentsPreview());
        }
    }

    public static boolean isCopyUsernameAsHandle() { return getBool("copy_username_as_handle"); }
    public static void setCopyUsernameAsHandle(boolean v) { setBool("copy_username_as_handle", v); }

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
