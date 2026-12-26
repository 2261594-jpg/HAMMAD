package com.yourcompany.sample;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import com.yourcompany.licensing.LicenseManager;

public class LicenseActivity extends Activity {

    private static final int C_BG       = 0xFF060B14;
    private static final int C_CARD     = 0xFF0C1424;
    private static final int C_BORDER   = 0xFF1A4B7C;
    private static final int C_ACCENT   = 0xFF18C3E6;
    private static final int C_RED_BTN  = 0xFFC61A1A;
    private static final int C_DOT      = 0xFF1DA1F2;
    private static final int C_TEXT     = 0xFFFFFFFF;
    private static final int C_DIM      = 0xFF8B9BB4;
    private static final int C_GREEN    = 0xFF3DDC84;
    private static final int C_RED      = 0xFFFF6B6B;
    private static final int C_ICON_BG  = 0xFF102033;

    private static final String TUTORIAL_URL        = "https://www.youtube.com/";
    private static final String REQUEST_CONTACT_URL = "mailto:you@example.com";
    private static final String APP_VERSION         = "1.0";

    private TextView tvStatusIcon, tvStatus, tvDetail, tvKey;
    private Button btnCheck, btnRequest, btnYoutube, btnContinue;
    private String deviceKey;

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(C_BG);
        getWindow().setNavigationBarColor(C_BG);
        setContentView(buildUi());

        deviceKey = LicenseManager.getDeviceId(this);
        tvKey.setText(deviceKey);
        runCheck();
    }

    private View buildUi() {
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(C_BG);

        ScrollView sv = new ScrollView(this);
        sv.setFillViewport(true);

        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(dp(16), dp(20), dp(16), dp(24));

        // 1. Intro Card
        LinearLayout introCard = card(dp(18), dp(16));
        TextView tvIntro = new TextView(this);
        tvIntro.setText(
            "FEED + is a powerful Facebook feed automation tool designed to streamline "
            + "your social media workflow. It lets you manage multiple sessions simultaneously, "
            + "fetch posts and submit comments at Lite Speed, track reactions in real time, "
            + "monitor comments, and automate repetitive tasks \u2013 all in a secure, fast environment."
        );
        tvIntro.setTextColor(C_DIM);
        tvIntro.setTextSize(14);
        tvIntro.setLineSpacing(dp(4), 1f);
        introCard.addView(tvIntro);
        col.addView(introCard);
        col.addView(spacer(dp(14)));

        // 2. Key Features Card
        LinearLayout featuresCard = card(dp(18), dp(18));

        LinearLayout headerRow = new LinearLayout(this);
        headerRow.setOrientation(LinearLayout.HORIZONTAL);
        headerRow.setGravity(Gravity.CENTER_VERTICAL);
        headerRow.setPadding(0, 0, 0, dp(16));

        TextView boltBadge = new TextView(this);
        boltBadge.setText("\u26A1");
        boltBadge.setTextSize(20);
        boltBadge.setGravity(Gravity.CENTER);
        GradientDrawable badgeBg = new GradientDrawable();
        badgeBg.setColor(C_ICON_BG);
        badgeBg.setCornerRadius(dp(12));
        badgeBg.setStroke(dp(1), C_ACCENT);
        boltBadge.setBackground(badgeBg);
        LinearLayout.LayoutParams badgeLp = new LinearLayout.LayoutParams(dp(46), dp(46));
        badgeLp.rightMargin = dp(14);
        boltBadge.setLayoutParams(badgeLp);
        headerRow.addView(boltBadge);

        LinearLayout headerText = new LinearLayout(this);
        headerText.setOrientation(LinearLayout.VERTICAL);

        TextView tvSub = new TextView(this);
        tvSub.setText("WHAT THIS APP DOES");
        tvSub.setTextColor(C_DIM);
        tvSub.setTextSize(10);
        tvSub.setLetterSpacing(0.14f);
        tvSub.setTypeface(Typeface.DEFAULT_BOLD);
        headerText.addView(tvSub);

        TextView tvTitle = new TextView(this);
        tvTitle.setText("Key Features");
        tvTitle.setTextColor(C_TEXT);
        tvTitle.setTextSize(18);
        tvTitle.setTypeface(Typeface.DEFAULT_BOLD);
        headerText.addView(tvTitle);

        headerRow.addView(headerText);
        featuresCard.addView(headerRow);

        View divider = new View(this);
        divider.setBackgroundColor(0xFF16253B);
        LinearLayout.LayoutParams divLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(1));
        divLp.bottomMargin = dp(14);
        divider.setLayoutParams(divLp);
        featuresCard.addView(divider);

        addFeatureRow(featuresCard, "\uD83D\uDE80", "Multi-Session Support",
                "Manage multiple Facebook sessions at the same time");
        addFeatureRow(featuresCard, "\uD83D\uDCCA", "Live Stats Tracking",
                "Monitor reactions, comments & skips in real time");
        addFeatureRow(featuresCard, "\uD83D\uDD14", "Smart Notifications",
                "Stay alerted with a fully configurable alert system");
        addFeatureRow(featuresCard, "\u23F1", "Schedule Manager",
                "Set time-based automation and custom schedules");
        addFeatureRow(featuresCard, "\uD83D\uDEE1\uFE0F", "Secure Key Access",
                "Protected by a live key-based approval system");
        addFeatureRow(featuresCard, "\uD83C\uDF10", "Facebook Feed Integration",
                "Directly connected to the Facebook feed engine");
        addFeatureRow(featuresCard, "\u26A1", "Fetch Post \u2013 Lite Speed",
                "Fetches new feed posts at maximum speed with minimal delay");
        addFeatureRow(featuresCard, "\uD83D\uDCAC", "Submit Comment \u2013 Lite Speed",
                "Posts comments instantly using a fast, low-latency pipeline");

        col.addView(featuresCard);
        col.addView(spacer(dp(14)));

        // 3. Live Licence Status & Device Key Card
        LinearLayout licenseCard = card(dp(16), dp(14));

        LinearLayout statusRow = new LinearLayout(this);
        statusRow.setOrientation(LinearLayout.HORIZONTAL);
        statusRow.setGravity(Gravity.CENTER_VERTICAL);

        tvStatusIcon = new TextView(this);
        tvStatusIcon.setText("\u23F3");
        tvStatusIcon.setTextSize(18);
        tvStatusIcon.setPadding(0, 0, dp(10), 0);
        statusRow.addView(tvStatusIcon);

        tvStatus = new TextView(this);
        tvStatus.setText("Checking licence\u2026");
        tvStatus.setTextColor(C_TEXT);
        tvStatus.setTextSize(14);
        tvStatus.setTypeface(Typeface.DEFAULT_BOLD);
        statusRow.addView(tvStatus);
        licenseCard.addView(statusRow);

        tvDetail = new TextView(this);
        tvDetail.setTextColor(C_DIM);
        tvDetail.setTextSize(12);
        tvDetail.setPadding(0, dp(4), 0, dp(10));
        licenseCard.addView(tvDetail);

        LinearLayout keyBox = new LinearLayout(this);
        keyBox.setOrientation(LinearLayout.VERTICAL);
        keyBox.setPadding(dp(12), dp(10), dp(12), dp(10));
        GradientDrawable keyBg = new GradientDrawable();
        keyBg.setColor(0xFF080E1A);
        keyBg.setCornerRadius(dp(10));
        keyBg.setStroke(dp(1), 0xFF1A2A42);
        keyBox.setBackground(keyBg);

        TextView keyLabel = new TextView(this);
        keyLabel.setText("YOUR DEVICE KEY  (TAP TO COPY)");
        keyLabel.setTextColor(C_DIM);
        keyLabel.setTextSize(9);
        keyLabel.setLetterSpacing(0.12f);
        keyLabel.setTypeface(Typeface.DEFAULT_BOLD);
        keyBox.addView(keyLabel);

        tvKey = new TextView(this);
        tvKey.setTextColor(C_ACCENT);
        tvKey.setTextSize(14);
        tvKey.setTypeface(Typeface.MONOSPACE);
        tvKey.setPadding(0, dp(3), 0, 0);
        keyBox.addView(tvKey);

        keyBox.setOnClickListener(v -> copyKey());
        licenseCard.addView(keyBox);

        LinearLayout miniActions = new LinearLayout(this);
        miniActions.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams miniLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        miniLp.topMargin = dp(10);
        miniActions.setLayoutParams(miniLp);

        btnCheck = miniButton("Check again", C_TEXT);
        LinearLayout.LayoutParams half1 = new LinearLayout.LayoutParams(0, dp(40), 1f);
        half1.rightMargin = dp(6);
        btnCheck.setLayoutParams(half1);
        btnCheck.setOnClickListener(v -> runCheck());
        miniActions.addView(btnCheck);

        btnRequest = miniButton("Request access", C_ACCENT);
        LinearLayout.LayoutParams half2 = new LinearLayout.LayoutParams(0, dp(40), 1f);
        half2.leftMargin = dp(6);
        btnRequest.setLayoutParams(half2);
        btnRequest.setOnClickListener(v -> requestAccess());
        miniActions.addView(btnRequest);

        licenseCard.addView(miniActions);
        col.addView(licenseCard);
        col.addView(spacer(dp(18)));

        // 4. Action Buttons
        btnYoutube = pillButton("\u25B6   Watch Tutorial on YouTube", C_RED_BTN, C_TEXT);
        btnYoutube.setOnClickListener(v -> openTutorial());
        col.addView(btnYoutube);
        col.addView(spacer(dp(12)));

        btnContinue = pillButton("Continue  \u2192", C_ACCENT, C_TEXT);
        btnContinue.setEnabled(false);
        btnContinue.setAlpha(0.45f);
        btnContinue.setOnClickListener(v -> openApp());
        col.addView(btnContinue);

        // 5. Footer
        TextView foot = new TextView(this);
        foot.setText("\u00A9 2026 Koja Babu \u2022 FEED + App \u2022 All Rights Reserved");
        foot.setTextColor(0xFF5D6E87);
        foot.setTextSize(11);
        foot.setGravity(Gravity.CENTER);
        foot.setPadding(0, dp(22), 0, dp(4));
        col.addView(foot);

        sv.addView(col);
        root.addView(sv);
        return root;
    }

    private void addFeatureRow(LinearLayout parent, String icon, String title, String desc) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(8), 0, dp(8));

        View dot = new View(this);
        GradientDrawable dotBg = new GradientDrawable();
        dotBg.setShape(GradientDrawable.OVAL);
        dotBg.setColor(C_DOT);
        dot.setBackground(dotBg);
        LinearLayout.LayoutParams dotLp = new LinearLayout.LayoutParams(dp(6), dp(6));
        dotLp.rightMargin = dp(12);
        dot.setLayoutParams(dotLp);
        row.addView(dot);

        TextView tvIcon = new TextView(this);
        tvIcon.setText(icon);
        tvIcon.setTextSize(18);
        tvIcon.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(dp(28), dp(28));
        iconLp.rightMargin = dp(12);
        tvIcon.setLayoutParams(iconLp);
        row.addView(tvIcon);

        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setLayoutParams(new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        TextView tvT = new TextView(this);
        tvT.setText(title);
        tvT.setTextColor(C_TEXT);
        tvT.setTextSize(14);
        tvT.setTypeface(Typeface.DEFAULT_BOLD);
        texts.addView(tvT);

        TextView tvD = new TextView(this);
        tvD.setText(desc);
        tvD.setTextColor(C_DIM);
        tvD.setTextSize(12);
        tvD.setPadding(0, dp(2), 0, 0);
        texts.addView(tvD);

        row.addView(texts);
        parent.addView(row);
    }

    private void runCheck() {
        setStatus("\u23F3", "Checking licence\u2026", C_TEXT, "Connecting to approval server\u2026");
        btnContinue.setEnabled(false);
        btnContinue.setAlpha(0.45f);

        LicenseManager.check(this, APP_VERSION, result -> {
            if (result.approved) {
                String plan = result.plan == null ? "" : (" \u00B7 " + capitalize(result.plan));
                setStatus("\u2705", "Approved" + plan, C_GREEN,
                        result.daysLeft + " day" + (result.daysLeft == 1 ? "" : "s")
                                + " remaining" + (result.fromCache ? " (offline cache)" : ""));
                btnContinue.setEnabled(true);
                btnContinue.setAlpha(1f);
            } else {
                setStatus("\u274C", "Not approved", C_RED, result.message);
                btnContinue.setEnabled(false);
                btnContinue.setAlpha(0.45f);
            }
        });
    }

    private void openTutorial() {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(TUTORIAL_URL)));
        } catch (Exception e) {
            Toast.makeText(this, "Could not open tutorial link.", Toast.LENGTH_SHORT).show();
        }
    }

    private void requestAccess() {
        String text = "Please approve my device key:\n" + deviceKey;
        try {
            if (REQUEST_CONTACT_URL.startsWith("mailto:")) {
                Intent i = new Intent(Intent.ACTION_SENDTO, Uri.parse(REQUEST_CONTACT_URL));
                i.putExtra(Intent.EXTRA_SUBJECT, "FEED + Licence Request");
                i.putExtra(Intent.EXTRA_TEXT, text);
                startActivity(i);
            } else {
                String sep = REQUEST_CONTACT_URL.contains("?") ? "&" : "?";
                startActivity(new Intent(Intent.ACTION_VIEW,
                        Uri.parse(REQUEST_CONTACT_URL + sep + "text=" + Uri.encode(text))));
            }
        } catch (Exception e) {
            copyKey();
            Toast.makeText(this, "Key copied \u2014 send it to the owner.", Toast.LENGTH_LONG).show();
        }
    }

    private void openApp() {
        Intent intent = new Intent(this, BatchRunnerActivity.class);
        startActivity(intent);
        finish();
    }

    private void copyKey() {
        ClipboardManager cm = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
        if (cm != null) {
            cm.setPrimaryClip(ClipData.newPlainText("device key", deviceKey));
            Toast.makeText(this, "Device key copied", Toast.LENGTH_SHORT).show();
        }
    }

    private void setStatus(String icon, String text, int color, String detail) {
        tvStatusIcon.setText(icon);
        tvStatus.setText(text);
        tvStatus.setTextColor(color);
        tvDetail.setText(detail == null ? "" : detail);
        tvDetail.setVisibility(detail == null ? View.GONE : View.VISIBLE);
    }

    private LinearLayout card(int padH, int padV) {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setPadding(dp(padH), dp(padV), dp(padH), dp(padV));
        GradientDrawable g = new GradientDrawable();
        g.setColor(C_CARD);
        g.setCornerRadius(dp(18));
        g.setStroke(dp(1), C_BORDER);
        c.setBackground(g);
        c.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        return c;
    }

    private Button pillButton(String text, int bg, int fg) {
        Button b = new Button(this);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextColor(fg);
        b.setTextSize(15);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        GradientDrawable g = new GradientDrawable();
        g.setColor(bg);
        g.setCornerRadius(dp(14));
        b.setBackground(g);
        b.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(52)));
        return b;
    }

    private Button miniButton(String text, int fg) {
        Button b = new Button(this);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextColor(fg);
        b.setTextSize(12);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        GradientDrawable g = new GradientDrawable();
        g.setColor(0xFF101C30);
        g.setCornerRadius(dp(10));
        g.setStroke(dp(1), C_BORDER);
        b.setBackground(g);
        return b;
    }

    private View spacer(int h) {
        View v = new View(this);
        v.setLayoutParams(new LinearLayout.LayoutParams(1, h));
        return v;
    }

    private static String capitalize(String s) {
        if (s == null || s.isEmpty()) return s;
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }
}
