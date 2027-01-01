package org.telegram.ui;

import static org.telegram.messenger.AndroidUtilities.dp;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.text.Editable;
import android.text.SpannableStringBuilder;
import android.text.TextWatcher;
import android.text.style.BackgroundColorSpan;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.core.content.FileProvider;

import org.json.JSONArray;
import org.json.JSONObject;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.R;
import org.telegram.messenger.ReGramConfig;
import org.telegram.messenger.ReGramStore;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.ActionBar.ThemeBind;
import org.telegram.ui.Components.LayoutHelper;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Local archive browser for deleted messages and edit revisions. */
public class ReGramArchiveActivity extends BaseFragment {

    private final long dialogFilter;
    private LinearLayout listContainer;
    private TextView emptyView;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US);

    public ReGramArchiveActivity() {
        this.dialogFilter = 0;
    }

    public ReGramArchiveActivity(android.os.Bundle args) {
        super(args);
        dialogFilter = args != null ? args.getLong("dialog_id", 0) : 0;
    }

    @Override
    protected boolean useSimpleActionBar() {
        return true;
    }

    @Override
    public View createView(Context context) {
        setHasOwnBackground(true);
        simpleActionBar.setBackButtonImage(R.drawable.ic_ab_back);
        simpleActionBar.setLargeTitle(true);
        simpleActionBar.setTitle("ReGram Archive");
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

        LinearLayout page = new LinearLayout(context);
        page.setOrientation(LinearLayout.VERTICAL);
        root.addView(page, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));

        EditText search = new EditText(context);
        search.setHint("Search archive");
        search.setSingleLine(true);
        search.setTextColor(getThemedColor(Theme.key_m3_onSurface));
        search.setHintTextColor(getThemedColor(Theme.key_m3_onSurfaceVariant));
        search.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
        search.setPadding(dp(16), dp(10), dp(16), dp(10));
        ThemeBind.fillBackground(search, Theme.createRoundRectDrawable(dp(20), getThemedColor(Theme.key_m3_surfaceContainer)), ThemeBind.of(Theme.key_m3_surfaceContainer), getResourceProvider());
        page.addView(search, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 16, 8, 16, 4));
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                loadArchive(s != null ? s.toString() : "");
            }
        });

        LinearLayout actions = new LinearLayout(context);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setPadding(dp(16), dp(4), dp(16), dp(8));
        page.addView(actions, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
        addButton(context, actions, "Export JSON", v -> exportArchive());
        addButton(context, actions, "Refresh", v -> loadArchive(search.getText().toString()));
        TextView ttl = new TextView(context);
        ttl.setText(ReGramConfig.getArchiveTtlDays() <= 0 ? "TTL off" : "TTL " + ReGramConfig.getArchiveTtlDays() + "d");
        ttl.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12);
        ttl.setPadding(dp(10), dp(8), dp(10), dp(8));
        ThemeBind.textColor(ttl, Theme.key_m3_primary, getResourceProvider());
        ttl.setOnClickListener(v -> {
            int[] vals = new int[]{0, 7, 30, 90};
            int cur = ReGramConfig.getArchiveTtlDays();
            int next = 0;
            for (int i = 0; i < vals.length; i++) {
                if (vals[i] == cur) { next = vals[(i + 1) % vals.length]; break; }
            }
            ReGramConfig.setArchiveTtlDays(next);
            ReGramStore.pruneByTtl();
            ttl.setText(next <= 0 ? "TTL off" : "TTL " + next + "d");
            loadArchive(search.getText().toString());
        });
        actions.addView(ttl, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, Gravity.CENTER_VERTICAL));

        ScrollView scrollView = new ScrollView(context);
        scrollView.setClipToPadding(false);
        scrollView.setPadding(0, 0, 0, dp(24) + AndroidUtilities.navigationBarHeight);
        page.addView(scrollView, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 0, 1f));

        listContainer = new LinearLayout(context);
        listContainer.setOrientation(LinearLayout.VERTICAL);
        listContainer.setPadding(dp(12), dp(4), dp(12), dp(16));
        scrollView.addView(listContainer, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        emptyView = new TextView(context);
        emptyView.setText("No archived messages");
        emptyView.setGravity(Gravity.CENTER);
        emptyView.setPadding(dp(24), dp(48), dp(24), dp(48));
        ThemeBind.textColor(emptyView, Theme.key_m3_onSurfaceVariant, getResourceProvider());

        loadArchive("");
        fragmentView = root;
        return root;
    }

    private void addButton(Context context, LinearLayout row, String label, View.OnClickListener listener) {
        TextView button = new TextView(context);
        button.setText(label);
        button.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12);
        button.setTypeface(AndroidUtilities.bold());
        button.setPadding(dp(10), dp(8), dp(10), dp(8));
        ThemeBind.textColor(button, Theme.key_m3_primary, getResourceProvider());
        button.setOnClickListener(listener);
        row.addView(button, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, Gravity.CENTER_VERTICAL, 0, 0, 8, 0));
    }

    private void loadArchive(String query) {
        if (listContainer == null) return;
        listContainer.removeAllViews();
        List<JSONObject> deleted = new ArrayList<>();
        Map<String, List<JSONObject>> editGroups = new HashMap<>();
        List<String> groupOrder = new ArrayList<>();
        try {
            JSONArray array = new JSONArray(ReGramStore.listArchive(query, dialogFilter));
            for (int i = 0; i < array.length(); i++) {
                JSONObject item = array.optJSONObject(i);
                if (item == null) continue;
                if ("edit".equals(item.optString("type"))) {
                    String key = item.optLong("dialog_id") + ":" + item.optInt("message_id");
                    List<JSONObject> group = editGroups.get(key);
                    if (group == null) {
                        group = new ArrayList<>();
                        editGroups.put(key, group);
                        groupOrder.add(key);
                    }
                    group.add(item);
                } else {
                    deleted.add(item);
                }
            }
        } catch (Throwable ignore) {
        }
        Context context = getContext();
        if (context == null) return;
        for (JSONObject item : deleted) {
            addDeletedCard(context, item);
        }
        for (String key : groupOrder) {
            List<JSONObject> group = editGroups.get(key);
            if (group != null && !group.isEmpty()) {
                addEditGroupCard(context, group.get(0));
            }
        }
        if (listContainer.getChildCount() == 0) {
            listContainer.addView(emptyView, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
        }
    }

    private LinearLayout createCard(Context context) {
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(14), dp(12), dp(14), dp(12));
        ThemeBind.fillBackground(card, Theme.createRoundRectDrawable(dp(18), getThemedColor(Theme.key_m3_surfaceContainer)), ThemeBind.of(Theme.key_m3_surfaceContainer), getResourceProvider());
        return card;
    }

    private void addDeletedCard(Context context, JSONObject item) {
        LinearLayout card = createCard(context);
        TextView header = new TextView(context);
        header.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12);
        header.setTypeface(AndroidUtilities.bold());
        long dialogId = item.optLong("dialog_id");
        int messageId = item.optInt("message_id");
        long deletedAt = item.optLong("deleted_at");
        long date = deletedAt > 0 ? deletedAt : item.optLong("date") * 1000L;
        header.setText("DELETED · msg #" + messageId + " · dialog " + dialogId + " · " + dateFormat.format(new Date(date)));
        ThemeBind.textColor(header, Theme.key_m3_primary, getResourceProvider());
        card.addView(header, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        TextView body = new TextView(context);
        body.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
        body.setTextIsSelectable(true);
        body.setText(item.optString("text"));
        ThemeBind.textColor(body, Theme.key_m3_onSurface, getResourceProvider());
        card.addView(body, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 6, 0, 4));

        TextView delete = new TextView(context);
        delete.setText("Delete entry");
        delete.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12);
        delete.setPadding(0, dp(4), 0, 0);
        ThemeBind.textColor(delete, Theme.key_text_RedRegular, getResourceProvider());
        delete.setOnClickListener(v -> confirmDeleteEntry(() -> {
            ReGramStore.deleteDeleted(dialogId, messageId);
            loadArchive("");
        }));
        card.addView(delete, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT));
        listContainer.addView(card, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 10));
    }

    private void addEditGroupCard(Context context, JSONObject first) {
        long dialogId = first.optLong("dialog_id");
        int messageId = first.optInt("message_id");
        LinearLayout card = createCard(context);
        TextView header = new TextView(context);
        header.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12);
        header.setTypeface(AndroidUtilities.bold());
        header.setText("EDITED · msg #" + messageId + " · dialog " + dialogId);
        ThemeBind.textColor(header, Theme.key_m3_primary, getResourceProvider());
        card.addView(header, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        String previous = null;
        try {
            JSONArray revisions = new JSONArray(ReGramStore.getEdits(dialogId, messageId));
            for (int i = 0; i < revisions.length(); i++) {
                JSONObject rev = revisions.optJSONObject(i);
                if (rev == null) continue;
                String text = rev.optString("text");
                long date = rev.optLong("date") * 1000L;
                long editId = rev.optLong("id");
                TextView stamp = new TextView(context);
                stamp.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11);
                stamp.setText(dateFormat.format(new Date(date > 0 ? date : System.currentTimeMillis())));
                ThemeBind.textColor(stamp, Theme.key_m3_onSurfaceVariant, getResourceProvider());
                card.addView(stamp, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 8, 0, 2));

                TextView body = new TextView(context);
                body.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
                body.setTextIsSelectable(true);
                if (previous == null) {
                    body.setText(text);
                } else {
                    body.setText(buildDiff(previous, text));
                }
                ThemeBind.textColor(body, Theme.key_m3_onSurface, getResourceProvider());
                card.addView(body, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
                previous = text;

                if (editId > 0) {
                    TextView delete = new TextView(context);
                    delete.setText("Delete revision");
                    delete.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11);
                    ThemeBind.textColor(delete, Theme.key_text_RedRegular, getResourceProvider());
                    final long idToDelete = editId;
                    delete.setOnClickListener(v -> confirmDeleteEntry(() -> {
                        ReGramStore.deleteEdit(idToDelete);
                        loadArchive("");
                    }));
                    card.addView(delete, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, 0, 2, 0, 0));
                }
            }
        } catch (Throwable ignore) {
        }
        listContainer.addView(card, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 10));
    }

    private void confirmDeleteEntry(Runnable action) {
        if (getParentActivity() == null) return;
        AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity(), getResourceProvider());
        builder.setTitle("Delete archive entry?");
        builder.setMessage("This cannot be undone.");
        builder.setPositiveButton("Delete", (dialog, which) -> action.run());
        builder.setNegativeButton("Cancel", null);
        showDialog(builder.create());
    }

    private static CharSequence buildDiff(String oldText, String newText) {
        String[] a = oldText == null ? new String[0] : oldText.trim().split("\\s+");
        String[] b = newText == null ? new String[0] : newText.trim().split("\\s+");
        if (oldText == null || oldText.isEmpty()) a = new String[0];
        if (newText == null || newText.isEmpty()) b = new String[0];
        if ((long) a.length * b.length > 20000) {
            return newText == null ? "" : newText;
        }
        int n = a.length;
        int m = b.length;
        int[][] dp = new int[n + 1][m + 1];
        for (int i = n - 1; i >= 0; i--) {
            for (int j = m - 1; j >= 0; j--) {
                dp[i][j] = a[i].equals(b[j]) ? dp[i + 1][j + 1] + 1 : Math.max(dp[i + 1][j], dp[i][j + 1]);
            }
        }
        SpannableStringBuilder out = new SpannableStringBuilder();
        int i = 0, j = 0;
        while (i < n && j < m) {
            if (a[i].equals(b[j])) {
                appendToken(out, a[i], 0);
                i++; j++;
            } else if (dp[i + 1][j] >= dp[i][j + 1]) {
                appendToken(out, a[i], 1);
                i++;
            } else {
                appendToken(out, b[j], 2);
                j++;
            }
        }
        while (i < n) { appendToken(out, a[i++], 1); }
        while (j < m) { appendToken(out, b[j++], 2); }
        return out;
    }

    private static void appendToken(SpannableStringBuilder out, String token, int type) {
        int start = out.length();
        out.append(token).append(' ');
        if (type != 0) {
            int color = type == 2 ? 0x5534A853 : 0x55EF4444;
            out.setSpan(new BackgroundColorSpan(color), start, out.length(), android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
    }

    private void exportArchive() {
        if (getParentActivity() == null) return;
        try {
            String json = ReGramStore.exportArchive();
            File out = new File(getParentActivity().getFilesDir(), "regram-archive.json");
            try (FileOutputStream fos = new FileOutputStream(out)) {
                fos.write(json.getBytes(StandardCharsets.UTF_8));
            }
            Uri uri = FileProvider.getUriForFile(getParentActivity(), ApplicationLoader.getApplicationId() + ".provider", out);
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("application/json");
            intent.putExtra(Intent.EXTRA_STREAM, uri);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            getParentActivity().startActivity(Intent.createChooser(intent, "Export ReGram Archive"));
        } catch (Throwable ignored) {
            AndroidUtilities.addToClipboard(ReGramStore.exportArchive());
        }
    }
}
