package org.telegram.ui;

import static org.telegram.messenger.AndroidUtilities.dp;

import android.content.Context;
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
import org.telegram.messenger.R;
import org.telegram.messenger.ReGramConfig;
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
        ThemeBind.backgroundColor(root, Theme.key_windowBackgroundGray, getResourceProvider());

        ScrollView scrollView = new ScrollView(context);
        scrollView.setFillViewport(true);
        scrollView.setClipToPadding(false);
        scrollView.setPadding(0, dp(8), 0, dp(32) + AndroidUtilities.navigationBarHeight);
        root.addView(scrollView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));

        LinearLayout content = new LinearLayout(context);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(16), dp(8), dp(16), dp(16));
        scrollView.addView(content, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        addSection(context, content, "Privacy & Ghost Mode", R.drawable.settings_privacy);
        addToggleRow(context, content, "ghost_mode", "Ghost Mode", "Block read receipts, typing and online status");
        addToggleRow(context, content, "send_offline", "Send Offline", "Go offline right after sending a message");
        addToggleRow(context, content, "read_on_interact", "Read on Interact", "Mark as read only after replying or reacting");
        addToggleRow(context, content, "save_restricted_content", "Save Restricted Content", "Allow saving, forwarding and screenshots", true);

        addSection(context, content, "Chat & Media", R.drawable.settings_chat);
        addToggleRow(context, content, "hide_sponsored", "Hide Sponsored Messages", "Hide ads in channels and bots");
        addToggleRow(context, content, "show_ids", "Show User / Chat ID & DC", "Append ID and Datacenter to profile status");
        addToggleRow(context, content, "forward_without_quote", "Forward Without Quote", "Add a menu action that drops the author name");
        addDoubleTapRow(context, content, "Double-Tap Action", "reaction");

        addSection(context, content, "Performance", R.drawable.settings_data);
        addToggleRow(context, content, "speed_boost", "Download Speed Boost", "Use larger parallel chunks", true);

        addSection(context, content, "UI Customization", R.drawable.settings_folders);
        addToggleRow(context, content, "hide_stories", "Hide Stories", "Hide the stories row in chats list");
        addToggleRow(context, content, "hide_gift_emoji_status", "Hide Gift / Emoji Status", "Hide gifts and emoji status on profiles", true);

        addSection(context, content, "Local Store & Filters", R.drawable.settings_folders);
        addToggleRow(context, content, "anti_delete", "Anti-Delete Archive", "Keep deleted messages locally (Rust core)");
        addToggleRow(context, content, "edit_history", "Edit History", "Keep every edited version locally (Rust core)");
        addToggleRow(context, content, "regex_filter_enabled", "Regex Keyword Filter", "Hide matching messages in groups");
        addRegexRow(context, content);

        fragmentView = root;
        return root;
    }

    private void addSection(Context context, LinearLayout content, String title, int iconRes) {
        LinearLayout header = new LinearLayout(context);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(8), dp(18), dp(8), dp(8));

        ImageView icon = new ImageView(context);
        icon.setImageResource(iconRes);
        icon.setColorFilter(Theme.getColor(Theme.key_m3_primary, getResourceProvider()), PorterDuff.Mode.SRC_IN);
        header.addView(icon, LayoutHelper.createLinear(18, 18, Gravity.CENTER_VERTICAL));

        TextView titleView = new TextView(context);
        titleView.setText(title);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
        titleView.setTypeface(AndroidUtilities.bold());
        ThemeBind.textColor(titleView, Theme.key_m3_primary, getResourceProvider());
        header.addView(titleView, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, Gravity.CENTER_VERTICAL, 8, 0, 0, 0));
        content.addView(header, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
    }

    private LinearLayout createCard(Context context, LinearLayout content) {
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        ThemeBind.fillBackground(card, Theme.createRoundRectDrawable(dp(24), Theme.getColor(Theme.key_m3_surfaceContainer, getResourceProvider())), ThemeBind.of(Theme.key_m3_surfaceContainer), getResourceProvider());
        card.setPadding(dp(4), dp(4), dp(4), dp(4));
        content.addView(card, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
        return card;
    }

    private void addToggleRow(Context context, LinearLayout content, String key, String title, String subtitle) {
        addToggleRow(context, content, key, title, subtitle, false);
    }

    private void addToggleRow(Context context, LinearLayout content, String key, String title, String subtitle, boolean last) {
        LinearLayout card = content.getChildCount() > 0 && content.getChildAt(content.getChildCount() - 1).getTag() != null && key.equals(content.getChildAt(content.getChildCount() - 1).getTag()) ? null : createCard(context, content);
        if (card == null) {
            card = (LinearLayout) content.getChildAt(content.getChildCount() - 1);
        }
        card.setTag(key);

        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(14), dp(12), dp(12), dp(12));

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
        row.addView(texts, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f, Gravity.CENTER_VERTICAL));

        Switch toggle = new Switch(context);
        toggle.setChecked(getBool(key));
        toggle.setOnCheckedChangeListener((buttonView, isChecked) -> setBool(key, isChecked));
        row.addView(toggle, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, Gravity.CENTER_VERTICAL, 8, 0, 0, 0));
        row.setOnClickListener(v -> toggle.toggle());

        card.addView(row, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
        if (!last) {
            View line = new View(context);
            ThemeBind.backgroundColor(line, Theme.key_m3_outlineVariant, getResourceProvider());
            card.addView(line, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 1, Gravity.CENTER_HORIZONTAL, 58, 0, 12, 0));
        }
        card.setTag(null);
    }

    private void addDoubleTapRow(Context context, LinearLayout content, String title, String subtitle) {
        LinearLayout card = createCard(context, content);
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(14), dp(12), dp(14), dp(12));

        LinearLayout texts = new LinearLayout(context);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView titleView = new TextView(context);
        titleView.setText(title);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
        titleView.setTypeface(AndroidUtilities.bold());
        ThemeBind.textColor(titleView, Theme.key_m3_onSurface, getResourceProvider());
        texts.addView(titleView, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
        TextView valueView = new TextView(context);
        valueView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12);
        ThemeBind.textColor(valueView, Theme.key_m3_onSurfaceVariant, getResourceProvider());
        valueView.setText("Action: " + ReGramConfig.getDoubleTapAction());
        texts.addView(valueView, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
        row.addView(texts, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f, Gravity.CENTER_VERTICAL));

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
            valueView.setText("Action: " + next);
        });
        card.addView(row, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
    }

    private void addRegexRow(Context context, LinearLayout content) {
        LinearLayout card = createCard(context, content);
        EditText editText = new EditText(context);
        editText.setHint("Regex pattern, e.g. (?i)spam|promo");
        editText.setSingleLine(true);
        editText.setInputType(InputType.TYPE_CLASS_TEXT);
        editText.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
        editText.setText(ReGramConfig.getRegexPattern());
        editText.setTextColor(Theme.getColor(Theme.key_m3_onSurface, getResourceProvider()));
        editText.setHintTextColor(Theme.getColor(Theme.key_m3_onSurfaceVariant, getResourceProvider()));
        editText.setBackground(null);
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
        card.addView(editText, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 14, 10, 14, 10));
    }

    private static boolean getBool(String key) {
        switch (key) {
            case "ghost_mode": return ReGramConfig.isGhostMode();
            case "send_offline": return ReGramConfig.isSendOffline();
            case "read_on_interact": return ReGramConfig.isReadOnInteract();
            case "save_restricted_content": return ReGramConfig.isSaveRestrictedContent();
            case "hide_sponsored": return ReGramConfig.isHideSponsored();
            case "show_ids": return ReGramConfig.isShowIds();
            case "forward_without_quote": return ReGramConfig.isForwardWithoutQuote();
            case "speed_boost": return ReGramConfig.isSpeedBoost();
            case "hide_stories": return ReGramConfig.isHideStories();
            case "hide_gift_emoji_status": return ReGramConfig.isHideGiftEmojiStatus();
            case "anti_delete": return ReGramConfig.isAntiDelete();
            case "edit_history": return ReGramConfig.isEditHistory();
            case "regex_filter_enabled": return ReGramConfig.isRegexFilterEnabled();
            default: return false;
        }
    }

    private static void setBool(String key, boolean value) {
        switch (key) {
            case "ghost_mode": ReGramConfig.setGhostMode(value); break;
            case "send_offline": ReGramConfig.setSendOffline(value); break;
            case "read_on_interact": ReGramConfig.setReadOnInteract(value); break;
            case "save_restricted_content": ReGramConfig.setSaveRestrictedContent(value); break;
            case "hide_sponsored": ReGramConfig.setHideSponsored(value); break;
            case "show_ids": ReGramConfig.setShowIds(value); break;
            case "forward_without_quote": ReGramConfig.setForwardWithoutQuote(value); break;
            case "speed_boost": ReGramConfig.setSpeedBoost(value); break;
            case "hide_stories": ReGramConfig.setHideStories(value); break;
            case "hide_gift_emoji_status": ReGramConfig.setHideGiftEmojiStatus(value); break;
            case "anti_delete": ReGramConfig.setAntiDelete(value); break;
            case "edit_history": ReGramConfig.setEditHistory(value); break;
            case "regex_filter_enabled": ReGramConfig.setRegexFilterEnabled(value); break;
        }
    }
}
