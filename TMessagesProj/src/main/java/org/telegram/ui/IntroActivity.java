/*
 * This is the source code of Telegram for Android v. 5.x.x.
 * It is licensed under GNU GPL v. 2 or later.
 * You should have received a copy of the license in this archive (see LICENSE).
 *
 * Copyright Nikolai Kudashov, 2013-2018.
 */

package org.telegram.ui;

import static org.telegram.messenger.AndroidUtilities.dp;

import android.animation.AnimatorSet;
import android.animation.ValueAnimator;
import android.content.Context;
import android.content.pm.ActivityInfo;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.browser.Browser;
import org.telegram.messenger.LocaleController;
import org.telegram.tgnet.ConnectionsManager;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.R;
import org.telegram.messenger.UserConfig;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.ScaleStateListAnimator;

/**
 * ReGram onboarding screen. Fixed dark Material 3 Expressive hero with a language
 * pill, wordmark and a tonal primary CTA; hands off to {@link LoginActivity}.
 */
public class IntroActivity extends BaseFragment {

    private static final int BACKGROUND_COLOR = 0xFF111318;
    private static final int SURFACE_HIGH = 0xFF252A33;
    private static final int ON_SURFACE = 0xFFE3E6EC;
    private static final int ON_SURFACE_VARIANT = 0xFFA9B1BE;
    private static final int PRIMARY_CONTAINER = 0xFF3451D1;
    private static final int ON_PRIMARY_CONTAINER = 0xFFE8ECFF;
    private static final int LINK_COLOR = 0xFFA8C7FA;

    private final int currentAccount = UserConfig.selectedAccount;
    private TextView startMessagingButton;
    private TextView languagePill;
    private LinearLayout bottomBar;
    private boolean startPressed;
    private boolean isOnLogout;
    private boolean destroyed;

    @Override
    public View createView(Context context) {
        FrameLayout root = new FrameLayout(context);
        root.setBackgroundColor(BACKGROUND_COLOR);
        root.setFitsSystemWindows(false);

        // Vertical column: pill row (top inset only there), weighted hero (centres between pill and CTA), bottom action stack.
        LinearLayout column = new LinearLayout(context);
        column.setOrientation(LinearLayout.VERTICAL);
        root.addView(column, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));

        // Language pill, top right
        languagePill = new TextView(context);
        languagePill.setGravity(Gravity.CENTER_VERTICAL);
        languagePill.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
        languagePill.setTypeface(AndroidUtilities.bold());
        languagePill.setTextColor(ON_SURFACE);
        languagePill.setPadding(dp(12), 0, dp(14), 0);
        languagePill.setSingleLine(true);
        DrawableCompatHelper.setRoundBackground(languagePill, SURFACE_HIGH, dp(999));
        android.graphics.drawable.Drawable globe = context.getResources().getDrawable(R.drawable.settings_language).mutate();
        globe.setColorFilter(ON_SURFACE, PorterDuff.Mode.SRC_IN);
        globe.setBounds(0, 0, dp(18), dp(18));
        languagePill.setCompoundDrawables(globe, null, null, null);
        languagePill.setCompoundDrawablePadding(dp(6));
        LocaleController.LocaleInfo localeInfo = LocaleController.getInstance().getCurrentLocaleInfo();
        languagePill.setText(localeInfo != null && !TextUtils.isEmpty(localeInfo.name) ? localeInfo.name : "English");
        languagePill.setOnClickListener(v -> {
            if (startPressed) {
                return;
            }
            presentFragment(new LanguageSelectActivity());
        });
        LinearLayout.LayoutParams pillLp = new LinearLayout.LayoutParams(LayoutHelper.WRAP_CONTENT, dp(36));
        pillLp.gravity = Gravity.END;
        pillLp.setMargins(0, 0, dp(16), 0);
        languagePill.setLayoutParams(pillLp);
        column.addView(languagePill);

        // Center hero, vertically centered in the space between pill and bottom stack
        LinearLayout center = new LinearLayout(context);
        center.setOrientation(LinearLayout.VERTICAL);
        center.setGravity(Gravity.CENTER_HORIZONTAL | Gravity.CENTER_VERTICAL);

        ImageView logoView = new ImageView(context);
        logoView.setImageResource(R.mipmap.ic_launcher_round);
        logoView.setScaleType(ImageView.ScaleType.FIT_CENTER);
        logoView.setContentDescription("ReGram");
        center.addView(logoView, LayoutHelper.createLinear(120, 120, Gravity.CENTER_HORIZONTAL, 0, 0, 0, 4));

        TextView wordmark = new TextView(context);
        wordmark.setText("ReGram");
        wordmark.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 36);
        wordmark.setTypeface(AndroidUtilities.bold());
        wordmark.setGravity(Gravity.CENTER);
        wordmark.setTextColor(ON_SURFACE);
        center.addView(wordmark, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, Gravity.CENTER_HORIZONTAL, 0, 8, 0, 0));

        TextView subtitle = new TextView(context);
        subtitle.setText("Your Telegram account, in Material 3 Expressive.");
        subtitle.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setTextColor(ON_SURFACE);
        subtitle.setLineSpacing(dp(2), 1f);
        center.addView(subtitle, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, Gravity.CENTER_HORIZONTAL, 28, 10, 28, 0));

        TextView disclaimer = new TextView(context);
        disclaimer.setText("An unofficial client, not made by Telegram.");
        disclaimer.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12);
        disclaimer.setGravity(Gravity.CENTER);
        disclaimer.setTextColor(ON_SURFACE_VARIANT);
        center.addView(disclaimer, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, Gravity.CENTER_HORIZONTAL, 28, 6, 28, 0));

        column.addView(center, new LinearLayout.LayoutParams(LayoutHelper.MATCH_PARENT, 0, 1f));

        // Bottom action stack
        bottomBar = new LinearLayout(context);
        bottomBar.setOrientation(LinearLayout.VERTICAL);
        bottomBar.setGravity(Gravity.CENTER_HORIZONTAL);
        LinearLayout.LayoutParams bottomLp = new LinearLayout.LayoutParams(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT);
        bottomLp.setMargins(dp(24), 0, dp(24), dp(24));
        bottomBar.setLayoutParams(bottomLp);
        column.addView(bottomBar);

        startMessagingButton = new TextView(context);
        startMessagingButton.setText("Start messaging \u2192");
        startMessagingButton.setGravity(Gravity.CENTER);
        startMessagingButton.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 16);
        startMessagingButton.setTypeface(AndroidUtilities.bold());
        startMessagingButton.setTextColor(ON_PRIMARY_CONTAINER);
        startMessagingButton.setPadding(dp(24), 0, dp(24), 0);
        GradientDrawable buttonBg = new GradientDrawable();
        buttonBg.setShape(GradientDrawable.RECTANGLE);
        buttonBg.setColor(PRIMARY_CONTAINER);
        buttonBg.setCornerRadius(dp(28));
        startMessagingButton.setBackground(buttonBg);
        ScaleStateListAnimator.apply(startMessagingButton, .02f, 1.2f);
        startMessagingButton.setOnClickListener(view -> {
            if (startPressed) {
                return;
            }
            startPressed = true;
            presentFragment(new LoginActivity().setIntroView(root, startMessagingButton), true);
            destroyed = true;
        });
        bottomBar.addView(startMessagingButton, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 56));

        TextView agreement = new TextView(context);
        agreement.setText("By continuing, you agree to Telegram's Terms of Service and Privacy Policy.");
        agreement.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12);
        agreement.setGravity(Gravity.CENTER);
        agreement.setTextColor(ON_SURFACE_VARIANT);
        agreement.setLineSpacing(dp(2), 1f);
        bottomBar.addView(agreement, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, Gravity.CENTER_HORIZONTAL, 6, 14, 6, 0));

        LinearLayout linksRow = new LinearLayout(context);
        linksRow.setOrientation(LinearLayout.HORIZONTAL);
        linksRow.setGravity(Gravity.CENTER);
        final String termsUrl = LocaleController.getString(R.string.TermsOfServiceUrl);
        final String privacyUrl = LocaleController.getString(R.string.PrivacyPolicyUrl);
        TextView terms = makeLink(context, "Terms of Service", termsUrl);
        TextView privacy = makeLink(context, "Privacy Policy", privacyUrl);
        linksRow.addView(terms, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT));
        TextView dot = new TextView(context);
        dot.setText(" \u2022 ");
        dot.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12);
        dot.setTextColor(ON_SURFACE_VARIANT);
        linksRow.addView(dot, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT));
        linksRow.addView(privacy, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT));
        bottomBar.addView(linksRow, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, Gravity.CENTER_HORIZONTAL, 0, 6, 0, 0));

        TextView regramPrivacy = makeLink(context, "ReGram's privacy policy", "https://github.com/26August/ReGram");
        bottomBar.addView(regramPrivacy, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, Gravity.CENTER_HORIZONTAL, 0, 8, 0, 0));

        applyWindowInsets(AndroidUtilities.statusBarHeight, AndroidUtilities.navigationBarHeight);

        ConnectionsManager.getInstance(currentAccount).updateDcSettings();
        LocaleController.getInstance().loadRemoteLanguages(currentAccount);
        fragmentView = root;
        return root;
    }

    @Override
    public ActionBar createActionBar(Context context) {
        return null;
    }

    @Override
    public boolean isSupportEdgeToEdge() {
        return true;
    }

    @Override
    public boolean drawEdgeNavigationBar() {
        return true;
    }

    @Override
    public void onInsets(int left, int top, int right, int bottom) {
        applyWindowInsets(top, bottom);
    }

    private void applyWindowInsets(int topInset, int bottomInset) {
        if (languagePill != null && languagePill.getLayoutParams() instanceof LinearLayout.LayoutParams) {
            LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) languagePill.getLayoutParams();
            int top = topInset + dp(12);
            if (lp.topMargin != top) {
                lp.topMargin = top;
                languagePill.setLayoutParams(lp);
            }
        }
        if (bottomBar != null && bottomBar.getLayoutParams() instanceof LinearLayout.LayoutParams) {
            LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) bottomBar.getLayoutParams();
            int bottom = bottomInset > 0 ? bottomInset + dp(16) : dp(24);
            if (lp.bottomMargin != bottom) {
                lp.bottomMargin = bottom;
                bottomBar.setLayoutParams(lp);
            }
        }
    }

    private TextView makeLink(Context context, String text, String url) {
        TextView view = new TextView(context);
        view.setText(text);
        view.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12);
        view.setTypeface(AndroidUtilities.bold());
        view.setTextColor(LINK_COLOR);
        view.setPadding(dp(4), dp(4), dp(4), dp(4));
        view.setOnClickListener(v -> {
            if (getParentActivity() != null) {
                Browser.openUrl(getParentActivity(), url);
            }
        });
        return view;
    }

    private static final class DrawableCompatHelper {
        static void setRoundBackground(View view, int color, float radius) {
            GradientDrawable bg = new GradientDrawable();
            bg.setShape(GradientDrawable.RECTANGLE);
            bg.setColor(color);
            bg.setCornerRadius(radius);
            view.setBackground(bg);
        }
    }

    private void applyStatusBarColor() {
        if (getParentActivity() != null && getParentActivity().getWindow() != null) {
            // Root draws #111318 full edge-to-edge; keep the status bar transparent over it.
            getParentActivity().getWindow().setStatusBarColor(Color.TRANSPARENT);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        applyStatusBarColor();
        AndroidUtilities.lockOrientation(getParentActivity(), ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
    }

    @Override
    public void onPause() {
        super.onPause();
        AndroidUtilities.unlockOrientation(getParentActivity());
    }

    @Override
    public void onFragmentDestroy() {
        super.onFragmentDestroy();
        destroyed = true;
        applyStatusBarColor();
        MessagesController.getGlobalMainSettings().edit().putLong("intro_crashed_time", 0).apply();
    }

    public IntroActivity setOnLogout() {
        isOnLogout = true;
        return this;
    }

    @Override
    public AnimatorSet onCustomTransitionAnimation(boolean isOpen, Runnable callback) {
        if (isOnLogout) {
            AnimatorSet set = new AnimatorSet().setDuration(50);
            set.playTogether(ValueAnimator.ofFloat());
            return set;
        }
        return null;
    }

    @Override
    public boolean isLightStatusBar() {
        return false;
    }

    @Override
    public int getNavigationBarColor() {
        return BACKGROUND_COLOR;
    }

    @Override
    public void onThemeColorsChanged() {
        if (fragmentView != null) {
            fragmentView.setBackgroundColor(BACKGROUND_COLOR);
        }
    }
}
