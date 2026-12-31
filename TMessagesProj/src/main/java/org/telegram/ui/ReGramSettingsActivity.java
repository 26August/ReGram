package org.telegram.ui;

import static org.telegram.messenger.AndroidUtilities.dp;

import android.content.Context;
import android.graphics.PorterDuff;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.ActionBar.ThemeBind;
import org.telegram.ui.Components.LayoutHelper;

/**
 * Skeleton entry point for ReGram-only features (Ghost Mode, Anti-Delete,
 * Regex filters, UI customization). Rows are placeholders for the upcoming
 * rust_core/ bridge.
 */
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

        TextView intro = new TextView(context);
        intro.setText("ReGram client features will live here. Wiring to the rust_core module lands in the next stage.");
        intro.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
        intro.setLineSpacing(dp(2), 1f);
        ThemeBind.textColor(intro, Theme.key_m3_onSurfaceVariant, getResourceProvider());
        content.addView(intro, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 12));

        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        ThemeBind.fillBackground(card, Theme.createRoundRectDrawable(dp(24), Theme.getColor(Theme.key_m3_surfaceContainer, getResourceProvider())), ThemeBind.of(Theme.key_m3_surfaceContainer), getResourceProvider());
        card.setPadding(dp(4), dp(4), dp(4), dp(4));
        content.addView(card, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        addRow(context, card, R.drawable.settings_privacy, "Ghost Mode", "Hide typing, online and read receipts", true);
        addRow(context, card, R.drawable.settings_data, "Anti-Delete", "Keep deleted messages and media", true);
        addRow(context, card, R.drawable.settings_folders, "Filters (Regex)", "Match and highlight messages by pattern", true);
        addRow(context, card, R.drawable.settings_chat, "UI Customization", "Theme, bubbles and layout tuning", false);

        fragmentView = root;
        return root;
    }

    private void addRow(Context context, LinearLayout parent, int iconRes, String title, String subtitle, boolean divider) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(12), dp(12), dp(12), dp(12));

        FrameLayout iconWrap = new FrameLayout(context);
        ThemeBind.fillBackground(iconWrap, Theme.createCircleDrawable(dp(40), Theme.getColor(Theme.key_m3_secondaryContainer, getResourceProvider())), ThemeBind.of(Theme.key_m3_secondaryContainer), getResourceProvider());
        ImageView icon = new ImageView(context);
        icon.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        icon.setImageResource(iconRes);
        icon.setColorFilter(Theme.getColor(Theme.key_m3_onSecondaryContainer, getResourceProvider()), PorterDuff.Mode.SRC_IN);
        iconWrap.addView(icon, LayoutHelper.createFrame(20, 20, Gravity.CENTER));
        row.addView(iconWrap, LayoutHelper.createLinear(40, 40));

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
        row.addView(texts, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f, Gravity.CENTER_VERTICAL, 12, 0, 0, 0));

        TextView badge = new TextView(context);
        badge.setText("Soon");
        badge.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11);
        badge.setTypeface(AndroidUtilities.bold());
        badge.setGravity(Gravity.CENTER);
        badge.setPadding(dp(8), dp(4), dp(8), dp(4));
        ThemeBind.fillBackground(badge, Theme.createRoundRectDrawable(dp(12), Theme.getColor(Theme.key_m3_surfaceContainerHigh, getResourceProvider())), ThemeBind.of(Theme.key_m3_surfaceContainerHigh), getResourceProvider());
        ThemeBind.textColor(badge, Theme.key_m3_onSurfaceVariant, getResourceProvider());
        row.addView(badge, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, Gravity.CENTER_VERTICAL, 8, 0, 0, 0));

        parent.addView(row, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        if (divider) {
            View line = new View(context);
            ThemeBind.backgroundColor(line, Theme.key_m3_outlineVariant, getResourceProvider());
            parent.addView(line, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 1, Gravity.CENTER_HORIZONTAL, 58, 0, 12, 0));
        }
    }
}
