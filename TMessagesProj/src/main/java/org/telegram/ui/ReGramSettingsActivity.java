package org.telegram.ui;

import static org.telegram.messenger.AndroidUtilities.dp;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.PorterDuff;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.R;
import org.telegram.messenger.ReGramConfig;
import org.telegram.messenger.ReGramStore;
import org.telegram.messenger.UserConfig;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.ActionBar.ThemeBind;
import org.telegram.ui.Components.LayoutHelper;

/** ReGram feature switches backed by {@link ReGramConfig}. */
public class ReGramSettingsActivity extends BaseFragment {

    @Override
    protected boolean useSimpleActionBar() {
        return true;
    }

    @Override
    public View createView(Context context) {
        setHasOwnBackground(true);
        simpleActionBar.setBackButtonImage(R.drawable.ic_ab_back);
        simpleActionBar.setLargeTitle(true);
        simpleActionBar.setTitle("ReGram Settings");
        simpleActionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                }
            }
        });
        if (parentLayout != null && parentLayout.isRightLayout()) {
            simpleActionBar.setBackButtonImage(R.drawable.ic_ab_close);
        }

        FrameLayout root = new FrameLayout(context);
        ThemeBind.backgroundColor(root, Theme.key_m3_surface, getResourceProvider());

        ScrollView scrollView = new ScrollView(context);
        scrollView.setFillViewport(true);
        scrollView.setClipToPadding(false);
        scrollView.setPadding(0, dp(4), 0, dp(32) + AndroidUtilities.navigationBarHeight);
        root.addView(scrollView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));

        LinearLayout content = new LinearLayout(context);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(16), dp(4), dp(16), dp(24));
        scrollView.addView(content, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        LinearLayout privacy = createSection(context, content, "Privacy & Ghost Mode", R.drawable.settings_privacy);
        addToggleRow(context, privacy, "ghost_mode", "Ghost Mode", "Hide activity using the fine-grained rules below", R.drawable.settings_privacy, Theme.key_m3_primaryContainer, Theme.key_m3_onPrimaryContainer);
        addToggleRow(context, privacy, "ghost_hide_read", "Hide Read Receipts", "Do not send read receipts while Ghost Mode is on", R.drawable.settings_policy, Theme.key_m3_secondaryContainer, Theme.key_m3_onSecondaryContainer);
        addToggleRow(context, privacy, "ghost_hide_typing", "Hide Typing & Recording", "Do not send typing, recording or upload activity", R.drawable.settings_chat, Theme.key_m3_tertiaryContainer, Theme.key_m3_onTertiaryContainer);
        addToggleRow(context, privacy, "ghost_hide_online", "Hide Online Status", "Keep your account offline while Ghost Mode is on", R.drawable.settings_privacy, Theme.key_m3_primaryContainer, Theme.key_m3_onPrimaryContainer);
        addToggleRow(context, privacy, "ghost_hide_story_views", "Hide Story Views", "Do not report story views", R.drawable.settings_stars, Theme.key_m3_secondaryContainer, Theme.key_m3_onSecondaryContainer);
        addToggleRow(context, privacy, "ghost_hide_post_views", "Hide Channel Post Views", "Do not increment channel post view counters", R.drawable.settings_channel, Theme.key_m3_tertiaryContainer, Theme.key_m3_onTertiaryContainer);
        addToggleRow(context, privacy, "send_offline", "Send Offline", "Go offline right after sending a message", R.drawable.settings_data, Theme.key_m3_secondaryContainer, Theme.key_m3_onSecondaryContainer);
        addToggleRow(context, privacy, "read_on_interact", "Read on Interact", "Mark as read only after replying or reacting", R.drawable.settings_chat, Theme.key_m3_tertiaryContainer, Theme.key_m3_onTertiaryContainer);
        addToggleRow(context, privacy, "save_restricted_content", "Save Restricted Content", "Allow saving, forwarding and screenshots", R.drawable.settings_features, Theme.key_m3_primaryContainer, Theme.key_m3_onPrimaryContainer);
        addToggleRow(context, privacy, "incognito_keyboard", "Incognito Keyboard", "Ask keyboards not to learn typed text", R.drawable.settings_privacy, Theme.key_m3_secondaryContainer, Theme.key_m3_onSecondaryContainer);
        addToggleRow(context, privacy, "anonymous_file_names", "Anonymous File Names", "Send photos and videos as photo.ext / video.ext files", R.drawable.settings_data, Theme.key_m3_tertiaryContainer, Theme.key_m3_onTertiaryContainer);
        addToggleRow(context, privacy, "hide_recents_preview", "Hide Preview in Recent Apps", "Hide chats in Android app switcher without blocking screenshots", R.drawable.settings_data, Theme.key_m3_primaryContainer, Theme.key_m3_onPrimaryContainer);

        LinearLayout chat = createSection(context, content, "Chat & Media", R.drawable.settings_chat);
        addToggleRow(context, chat, "hide_sponsored", "Hide Sponsored Messages", "Hide ads in channels and bots", R.drawable.settings_features, Theme.key_m3_secondaryContainer, Theme.key_m3_onSecondaryContainer);
        addToggleRow(context, chat, "show_ids", "Show User / Chat ID & DC", "Append ID and Datacenter to profile status", R.drawable.settings_account, Theme.key_m3_tertiaryContainer, Theme.key_m3_onTertiaryContainer);
        addToggleRow(context, chat, "forward_without_quote", "Forward Without Quote", "Add a menu action that drops the author name", R.drawable.settings_chat, Theme.key_m3_primaryContainer, Theme.key_m3_onPrimaryContainer);
        addToggleRow(context, chat, "hide_channel_share_button", "Hide Channel Share Button", "Hide the round share button on channel posts", R.drawable.settings_chat, Theme.key_m3_secondaryContainer, Theme.key_m3_onSecondaryContainer);
        addToggleRow(context, chat, "copy_username_as_handle", "Copy Username as @handle", "Copy @username instead of a t.me link", R.drawable.settings_account, Theme.key_m3_tertiaryContainer, Theme.key_m3_onTertiaryContainer);
        addDoubleTapRow(context, chat);

        LinearLayout performance = createSection(context, content, "Performance", R.drawable.settings_data);
        addToggleRow(context, performance, "speed_boost", "Download Speed Boost", "Use larger parallel chunks", R.drawable.settings_power, Theme.key_m3_tertiaryContainer, Theme.key_m3_onTertiaryContainer);

        LinearLayout ui = createSection(context, content, "UI Customization", R.drawable.settings_folders);
        addToggleRow(context, ui, "hide_stories", "Hide Stories", "Hide the stories row in chats list and profiles", R.drawable.settings_stars, Theme.key_m3_secondaryContainer, Theme.key_m3_onSecondaryContainer);
        addToggleRow(context, ui, "hide_story_avatars", "Hide Story Avatars", "Tap an avatar to open the profile instead of stories", R.drawable.settings_stars, Theme.key_m3_tertiaryContainer, Theme.key_m3_onTertiaryContainer);
        addToggleRow(context, ui, "hide_gift_emoji_status", "Hide Gift / Emoji Status", "Hide gifts and emoji status on profiles", R.drawable.settings_gift, Theme.key_m3_primaryContainer, Theme.key_m3_onPrimaryContainer);
        addToggleRow(context, ui, "hide_last_message_preview", "Hide Last Message Preview", "Show chat list previews under a spoiler", R.drawable.settings_chat, Theme.key_m3_secondaryContainer, Theme.key_m3_onSecondaryContainer);
        addToggleRow(context, ui, "hide_profile_gifts", "Hide Profile Gifts & Actions", "Hide gift buttons, tabs and gift messages", R.drawable.settings_gift, Theme.key_m3_primaryContainer, Theme.key_m3_onPrimaryContainer);
        addToggleRow(context, ui, "hide_premium_noise", "Hide Premium & Badges Noise", "Hide premium stars, verified badges, ratings and upsells", R.drawable.settings_stars, Theme.key_m3_tertiaryContainer, Theme.key_m3_onTertiaryContainer);
        addToggleRow(context, ui, "hide_banners_prompts", "Hide Banners & Prompts", "Hide promo hints, PSA, similar channels and permission or call prompts", R.drawable.settings_policy, Theme.key_m3_secondaryContainer, Theme.key_m3_onSecondaryContainer);
        addToggleRow(context, ui, "hide_recent_launcher", "Hide Recent Launcher Shortcuts", "Do not push frequent chats to the app launcher", R.drawable.settings_data, Theme.key_m3_primaryContainer, Theme.key_m3_onPrimaryContainer);

        LinearLayout store = createSection(context, content, "Local Store & Filters", R.drawable.settings_policy);
        addToggleRow(context, store, "anti_delete", "Anti-Delete Archive", "Active: Java hook + rust_core SQLite store", R.drawable.settings_folders, Theme.key_m3_tertiaryContainer, Theme.key_m3_onTertiaryContainer);
        addToggleRow(context, store, "edit_history", "Edit History", "Keep edit revisions in local SQLite", R.drawable.settings_folders, Theme.key_m3_secondaryContainer, Theme.key_m3_onSecondaryContainer);
        addArchiveRow(context, store);
        addArchiveTtlRow(context, store);
        addToggleRow(context, store, "regex_filter_enabled", "Regex Keyword Filter", "Active: rust_core regex with Java fallback", R.drawable.settings_features, Theme.key_m3_primaryContainer, Theme.key_m3_onPrimaryContainer);
        addRegexRow(context, store);

        fragmentView = root;
        return root;
    }

    private LinearLayout createSection(Context context, LinearLayout content, String title, int iconRes) {
        LinearLayout header = new LinearLayout(context);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(8), dp(20), dp(8), dp(8));

        ImageView icon = new ImageView(context);
        icon.setImageResource(iconRes);
        ThemeBind.colorFilter(icon, Theme.key_m3_primary, getResourceProvider(), PorterDuff.Mode.SRC_IN);
        header.addView(icon, LayoutHelper.createLinear(18, 18, Gravity.CENTER_VERTICAL));

        TextView titleView = new TextView(context);
        titleView.setText(title);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
        titleView.setTypeface(AndroidUtilities.bold());
        ThemeBind.textColor(titleView, Theme.key_m3_primary, getResourceProvider());
        header.addView(titleView, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, Gravity.CENTER_VERTICAL, 8, 0, 0, 0));
        content.addView(header, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        ThemeBind.fillBackground(card, Theme.createRoundRectDrawable(dp(24), getThemedColor(Theme.key_m3_surfaceContainer)), ThemeBind.of(Theme.key_m3_surfaceContainer), getResourceProvider());
        card.setPadding(dp(4), dp(4), dp(4), dp(4));
        content.addView(card, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
        return card;
    }

    private void addDivider(Context context, LinearLayout card) {
        View line = new View(context);
        ThemeBind.backgroundColor(line, Theme.key_m3_outlineVariant, getResourceProvider());
        card.addView(line, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 1, Gravity.CENTER_HORIZONTAL, 54, 0, 12, 0));
    }

    private FrameLayout createBadge(Context context, int iconRes, int bgKey, int fgKey) {
        FrameLayout badge = new FrameLayout(context);
        ThemeBind.fillBackground(badge, Theme.createCircleDrawable(dp(32), getThemedColor(bgKey)), ThemeBind.of(bgKey), getResourceProvider());
        ImageView icon = new ImageView(context);
        icon.setImageResource(iconRes);
        icon.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        ThemeBind.colorFilter(icon, fgKey, getResourceProvider(), PorterDuff.Mode.SRC_IN);
        badge.addView(icon, LayoutHelper.createFrame(18, 18, Gravity.CENTER));
        return badge;
    }

    private void addToggleRow(Context context, LinearLayout card, String key, String title, String subtitle, int iconRes, int bgKey, int fgKey) {
        if (card.getChildCount() > 0) {
            addDivider(context, card);
        }
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(12), dp(12), dp(12), dp(12));

        row.addView(createBadge(context, iconRes, bgKey, fgKey), LayoutHelper.createLinear(32, 32, Gravity.CENTER_VERTICAL));

        LinearLayout texts = new LinearLayout(context);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView titleView = new TextView(context);
        titleView.setText(title);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
        titleView.setTypeface(AndroidUtilities.bold());
        ThemeBind.textColor(titleView, Theme.key_m3_onSurface, getResourceProvider());
        texts.addView(titleView, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
        TextView subtitleView = new TextView(context);
        subtitleView.setText(subtitle);
        subtitleView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12);
        ThemeBind.textColor(subtitleView, Theme.key_m3_onSurfaceVariant, getResourceProvider());
        texts.addView(subtitleView, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
        row.addView(texts, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f, Gravity.CENTER_VERTICAL, 12, 0, 8, 0));

        Switch toggle = new Switch(context);
        styleSwitch(toggle);
        toggle.setChecked(getBool(key));
        toggle.setOnCheckedChangeListener((buttonView, isChecked) -> setBool(key, isChecked));
        row.addView(toggle, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, Gravity.CENTER_VERTICAL));
        row.setOnClickListener(v -> toggle.toggle());

        card.addView(row, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
    }

    private void styleSwitch(Switch toggle) {
        final int[][] states = new int[][]{ new int[]{ android.R.attr.state_checked }, new int[]{} };
        final int[] track = new int[]{
            getThemedColor(Theme.key_m3_primaryContainer),
            getThemedColor(Theme.key_m3_outlineVariant)
        };
        final int[] thumb = new int[]{
            getThemedColor(Theme.key_m3_primary),
            getThemedColor(Theme.key_m3_onSurfaceVariant)
        };
        toggle.setTrackTintList(new ColorStateList(states, track));
        toggle.setThumbTintList(new ColorStateList(states, thumb));
    }

    private void addDoubleTapRow(Context context, LinearLayout card) {
        if (card.getChildCount() > 0) {
            addDivider(context, card);
        }
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(12), dp(12), dp(12), dp(12));

        row.addView(createBadge(context, R.drawable.settings_features, Theme.key_m3_tertiaryContainer, Theme.key_m3_onTertiaryContainer), LayoutHelper.createLinear(32, 32, Gravity.CENTER_VERTICAL));

        LinearLayout texts = new LinearLayout(context);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView titleView = new TextView(context);
        titleView.setText("Double-Tap Action");
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
        titleView.setTypeface(AndroidUtilities.bold());
        ThemeBind.textColor(titleView, Theme.key_m3_onSurface, getResourceProvider());
        texts.addView(titleView, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
        TextView valueView = new TextView(context);
        valueView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12);
        ThemeBind.textColor(valueView, Theme.key_m3_onSurfaceVariant, getResourceProvider());
        valueView.setText(doubleTapLabel(ReGramConfig.getDoubleTapAction()));
        texts.addView(valueView, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
        row.addView(texts, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f, Gravity.CENTER_VERTICAL, 12, 0, 8, 0));

        row.setOnClickListener(v -> {
            String current = ReGramConfig.getDoubleTapAction();
            String next;
            if (ReGramConfig.DOUBLE_TAP_REACTION.equals(current)) {
                next = ReGramConfig.DOUBLE_TAP_REPLY;
            } else if (ReGramConfig.DOUBLE_TAP_REPLY.equals(current)) {
                next = ReGramConfig.DOUBLE_TAP_COPY;
            } else if (ReGramConfig.DOUBLE_TAP_COPY.equals(current)) {
                next = ReGramConfig.DOUBLE_TAP_FORWARD;
            } else {
                next = ReGramConfig.DOUBLE_TAP_REACTION;
            }
            ReGramConfig.setDoubleTapAction(next);
            valueView.setText(doubleTapLabel(next));
        });
        card.addView(row, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
    }

    private static String doubleTapLabel(String action) {
        if (ReGramConfig.DOUBLE_TAP_REPLY.equals(action)) {
            return "Action: Reply";
        } else if (ReGramConfig.DOUBLE_TAP_COPY.equals(action)) {
            return "Action: Copy";
        } else if (ReGramConfig.DOUBLE_TAP_FORWARD.equals(action)) {
            return "Action: Forward";
        }
        return "Action: Reaction";
    }

    private void addArchiveRow(Context context, LinearLayout card) {
        addActionRow(context, card, "ReGram Archive", "Search deleted messages and edit revisions, delete entries, export JSON", "Open", v -> presentFragment(new ReGramArchiveActivity()));
    }

    private void addArchiveTtlRow(Context context, LinearLayout card) {
        if (card.getChildCount() > 0) {
            addDivider(context, card);
        }
        int[] values = new int[]{0, 7, 30, 90};
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(12), dp(12), dp(12), dp(12));
        row.addView(createBadge(context, R.drawable.settings_data, Theme.key_m3_secondaryContainer, Theme.key_m3_onSecondaryContainer), LayoutHelper.createLinear(32, 32, Gravity.CENTER_VERTICAL));
        LinearLayout texts = new LinearLayout(context);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView titleView = new TextView(context);
        titleView.setText("Archive TTL");
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
        titleView.setTypeface(AndroidUtilities.bold());
        ThemeBind.textColor(titleView, Theme.key_m3_onSurface, getResourceProvider());
        texts.addView(titleView, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
        TextView valueView = new TextView(context);
        valueView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12);
        ThemeBind.textColor(valueView, Theme.key_m3_onSurfaceVariant, getResourceProvider());
        valueView.setText(ttlLabel(ReGramConfig.getArchiveTtlDays()));
        texts.addView(valueView, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
        row.addView(texts, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f, Gravity.CENTER_VERTICAL, 12, 0, 8, 0));
        row.setOnClickListener(v -> {
            int current = ReGramConfig.getArchiveTtlDays();
            int next = 0;
            for (int i = 0; i < values.length; i++) {
                if (values[i] == current) {
                    next = values[(i + 1) % values.length];
                    break;
                }
            }
            ReGramConfig.setArchiveTtlDays(next);
            ReGramStore.pruneByTtl();
            valueView.setText(ttlLabel(next));
        });
        card.addView(row, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
    }

    private void addActionRow(Context context, LinearLayout card, String title, String subtitle, String action, View.OnClickListener listener) {
        if (card.getChildCount() > 0) {
            addDivider(context, card);
        }
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(12), dp(12), dp(12), dp(12));
        row.addView(createBadge(context, R.drawable.settings_folders, Theme.key_m3_tertiaryContainer, Theme.key_m3_onTertiaryContainer), LayoutHelper.createLinear(32, 32, Gravity.CENTER_VERTICAL));
        LinearLayout texts = new LinearLayout(context);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView titleView = new TextView(context);
        titleView.setText(title);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
        titleView.setTypeface(AndroidUtilities.bold());
        ThemeBind.textColor(titleView, Theme.key_m3_onSurface, getResourceProvider());
        texts.addView(titleView, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
        TextView subtitleView = new TextView(context);
        subtitleView.setText(subtitle);
        subtitleView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12);
        ThemeBind.textColor(subtitleView, Theme.key_m3_onSurfaceVariant, getResourceProvider());
        texts.addView(subtitleView, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
        row.addView(texts, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f, Gravity.CENTER_VERTICAL, 12, 0, 8, 0));
        TextView actionView = new TextView(context);
        actionView.setText(action);
        actionView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
        actionView.setTypeface(AndroidUtilities.bold());
        ThemeBind.textColor(actionView, Theme.key_m3_primary, getResourceProvider());
        row.addView(actionView, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, Gravity.CENTER_VERTICAL));
        row.setOnClickListener(listener);
        card.addView(row, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
    }

    private static String ttlLabel(int days) {
        return days <= 0 ? "Keep forever" : "Remove after " + days + " days";
    }

    private void addRegexRow(Context context, LinearLayout card) {
        if (card.getChildCount() > 0) {
            addDivider(context, card);
        }
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(12), dp(10), dp(12), dp(12));

        row.addView(createBadge(context, R.drawable.settings_policy, Theme.key_m3_primaryContainer, Theme.key_m3_onPrimaryContainer), LayoutHelper.createLinear(32, 32, Gravity.TOP, 0, 2, 0, 0));

        LinearLayout texts = new LinearLayout(context);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView titleView = new TextView(context);
        titleView.setText("Regex pattern");
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
        titleView.setTypeface(AndroidUtilities.bold());
        ThemeBind.textColor(titleView, Theme.key_m3_onSurface, getResourceProvider());
        texts.addView(titleView, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        EditText editText = new EditText(context);
        editText.setHint("e.g. (?i)spam|promo");
        editText.setSingleLine(true);
        editText.setInputType(InputType.TYPE_CLASS_TEXT);
        editText.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
        editText.setText(ReGramConfig.getRegexPattern());
        editText.setTextColor(getThemedColor(Theme.key_m3_onSurface));
        editText.setHintTextColor(getThemedColor(Theme.key_m3_onSurfaceVariant));
        editText.setBackground(null);
        editText.setPadding(0, dp(4), 0, dp(2));
        editText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                ReGramConfig.setRegexPattern(s != null ? s.toString() : "");
            }
        });
        texts.addView(editText, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 2, 0, 0));
        row.addView(texts, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f, Gravity.CENTER_VERTICAL, 12, 0, 0, 0));
        card.addView(row, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
    }

    private static boolean getBool(String key) {
        switch (key) {
            case "ghost_mode": return ReGramConfig.isGhostMode();
            case "ghost_hide_read": return ReGramConfig.isGhostHideRead();
            case "ghost_hide_typing": return ReGramConfig.isGhostHideTyping();
            case "ghost_hide_online": return ReGramConfig.isGhostHideOnline();
            case "ghost_hide_story_views": return ReGramConfig.isGhostHideStoryViews();
            case "ghost_hide_post_views": return ReGramConfig.isGhostHidePostViews();
            case "send_offline": return ReGramConfig.isSendOffline();
            case "read_on_interact": return ReGramConfig.isReadOnInteract();
            case "save_restricted_content": return ReGramConfig.isSaveRestrictedContent();
            case "hide_sponsored": return ReGramConfig.isHideSponsored();
            case "show_ids": return ReGramConfig.isShowIds();
            case "forward_without_quote": return ReGramConfig.isForwardWithoutQuote();
            case "speed_boost": return ReGramConfig.isSpeedBoost();
            case "hide_stories": return ReGramConfig.isHideStories();
            case "hide_gift_emoji_status": return ReGramConfig.isHideGiftEmojiStatus();
            case "hide_profile_gifts": return ReGramConfig.isHideProfileGifts();
            case "hide_premium_noise": return ReGramConfig.isHidePremiumNoise();
            case "hide_banners_prompts": return ReGramConfig.isHideBannersPrompts();
            case "hide_recent_launcher": return ReGramConfig.isHideRecentLauncher();
            case "anti_delete": return ReGramConfig.isAntiDelete();
            case "edit_history": return ReGramConfig.isEditHistory();
            case "regex_filter_enabled": return ReGramConfig.isRegexFilterEnabled();
            case "hide_last_message_preview": return ReGramConfig.isHideLastMessagePreview();
            case "hide_channel_share_button": return ReGramConfig.isHideChannelShareButton();
            case "hide_story_avatars": return ReGramConfig.isHideStoryAvatars();
            case "incognito_keyboard": return ReGramConfig.isIncognitoKeyboard();
            case "anonymous_file_names": return ReGramConfig.isAnonymousFileNames();
            case "hide_recents_preview": return ReGramConfig.isHideRecentsPreview();
            case "copy_username_as_handle": return ReGramConfig.isCopyUsernameAsHandle();
            default: return false;
        }
    }

    private void setBool(String key, boolean value) {
        switch (key) {
            case "ghost_mode": ReGramConfig.setGhostMode(value); break;
            case "ghost_hide_read": ReGramConfig.setGhostHideRead(value); break;
            case "ghost_hide_typing": ReGramConfig.setGhostHideTyping(value); break;
            case "ghost_hide_online": ReGramConfig.setGhostHideOnline(value); break;
            case "ghost_hide_story_views": ReGramConfig.setGhostHideStoryViews(value); break;
            case "ghost_hide_post_views": ReGramConfig.setGhostHidePostViews(value); break;
            case "send_offline": ReGramConfig.setSendOffline(value); break;
            case "read_on_interact": ReGramConfig.setReadOnInteract(value); break;
            case "save_restricted_content": ReGramConfig.setSaveRestrictedContent(value); break;
            case "hide_sponsored": ReGramConfig.setHideSponsored(value); break;
            case "show_ids": ReGramConfig.setShowIds(value); break;
            case "forward_without_quote": ReGramConfig.setForwardWithoutQuote(value); break;
            case "speed_boost": ReGramConfig.setSpeedBoost(value); break;
            case "hide_stories": ReGramConfig.setHideStories(value); break;
            case "hide_gift_emoji_status": ReGramConfig.setHideGiftEmojiStatus(value); break;
            case "hide_profile_gifts": ReGramConfig.setHideProfileGifts(value); break;
            case "hide_premium_noise": ReGramConfig.setHidePremiumNoise(value); break;
            case "hide_banners_prompts": ReGramConfig.setHideBannersPrompts(value); break;
            case "hide_recent_launcher": ReGramConfig.setHideRecentLauncher(value); break;
            case "anti_delete": ReGramConfig.setAntiDelete(value); break;
            case "edit_history": ReGramConfig.setEditHistory(value); break;
            case "regex_filter_enabled": ReGramConfig.setRegexFilterEnabled(value); break;
            case "hide_last_message_preview": ReGramConfig.setHideLastMessagePreview(value); break;
            case "hide_channel_share_button": ReGramConfig.setHideChannelShareButton(value); break;
            case "hide_story_avatars": ReGramConfig.setHideStoryAvatars(value); break;
            case "incognito_keyboard": ReGramConfig.setIncognitoKeyboard(value); break;
            case "anonymous_file_names": ReGramConfig.setAnonymousFileNames(value); break;
            case "hide_recents_preview":
                ReGramConfig.setHideRecentsPreview(value);
                ReGramConfig.syncRecents(getParentActivity());
                break;
            case "copy_username_as_handle": ReGramConfig.setCopyUsernameAsHandle(value); break;
        }
        if ("hide_last_message_preview".equals(key) || "hide_channel_share_button".equals(key) || "hide_story_avatars".equals(key) || "hide_stories".equals(key) || "hide_profile_gifts".equals(key) || "hide_premium_noise".equals(key) || "hide_banners_prompts".equals(key) || "hide_recent_launcher".equals(key)) {
            NotificationCenter.getInstance(UserConfig.selectedAccount).postNotificationName(NotificationCenter.dialogsNeedReload);
            NotificationCenter.getInstance(UserConfig.selectedAccount).postNotificationName(NotificationCenter.updateInterfaces, 0);
        }
    }
}
