package org.telegram.messenger;

/** Granular ghost mode rules with per-chat tri-state overrides. */
public final class GhostHelper {

    public static final int OVERRIDE_DEFAULT = 0;
    public static final int OVERRIDE_ALWAYS = 1;
    public static final int OVERRIDE_NEVER = 2;

    public static final int KIND_READ = 0;
    public static final int KIND_TYPING = 1;
    public static final int KIND_ONLINE = 2;
    public static final int KIND_STORY_VIEWS = 3;
    public static final int KIND_POST_VIEWS = 4;

    private GhostHelper() {
    }

    public static boolean isAnyRule() {
        return ReGramConfig.isGhostMode() || ReGramConfig.hasGhostChatOverrides();
    }

    public static int getOverride(long dialogId, int kind) {
        return ReGramConfig.getGhostOverride(dialogId, kind);
    }

    public static void setOverride(long dialogId, int kind, int state) {
        ReGramConfig.setGhostOverride(dialogId, kind, state);
    }

    public static void cycleOverride(long dialogId, int kind) {
        int next = (getOverride(dialogId, kind) + 1) % 3;
        setOverride(dialogId, kind, next);
    }

    public static String labelForState(int state) {
        if (state == OVERRIDE_ALWAYS) return "Always hide";
        if (state == OVERRIDE_NEVER) return "Never hide";
        return "Default";
    }

    public static boolean shouldSuppress(long dialogId, int kind) {
        if (!isAnyRule()) return false;
        if (dialogId != 0 && kind != KIND_ONLINE) {
            int override = getOverride(dialogId, kind);
            if (override == OVERRIDE_NEVER) return false;
            if (override == OVERRIDE_ALWAYS) return true;
        }
        if (!ReGramConfig.isGhostMode()) return false;
        switch (kind) {
            case KIND_READ: return ReGramConfig.isGhostHideRead();
            case KIND_TYPING: return ReGramConfig.isGhostHideTyping();
            case KIND_ONLINE: return ReGramConfig.isGhostHideOnline();
            case KIND_STORY_VIEWS: return ReGramConfig.isGhostHideStoryViews();
            case KIND_POST_VIEWS: return ReGramConfig.isGhostHidePostViews();
        }
        return false;
    }
}
