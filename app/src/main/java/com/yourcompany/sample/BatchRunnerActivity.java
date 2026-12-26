package com.yourcompany.sample;

import android.app.Activity;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.Random;

public class BatchRunnerActivity extends Activity {

    private static final int C_BG     = 0xFF060B14;
    private static final int C_CARD   = 0xFF0C1424;
    private static final int C_BORDER = 0xFF1A4B7C;
    private static final int C_ACCENT = 0xFF18C3E6;
    private static final int C_RED    = 0xFFC61A1A;
    private static final int C_TEXT   = 0xFFFFFFFF;
    private static final int C_DIM    = 0xFF8B9BB4;

    private static final String[] COMMENTS = {
        "kamal",
        "alaaa bhai",
        "bohat khooob",
        "shehzada",
        "love"
    };

    private EditText etBatchSize, etDelaySec;
    private TextView tvBatchStatus, tvLog;
    private ProgressBar progressBar;
    private Button btnStart, btnStop;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Random random = new Random();

    private boolean running = false;
    private int batchSize = 50;
    private int batchNumber = 1;
    private int processedInBatch = 0;
    private int totalProcessed = 0;
    private int commentIndex = 0;

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(C_BG);
        getWindow().setNavigationBarColor(C_BG);
        setContentView(buildUi());
    }

    private View buildUi() {
        ScrollView sv = new ScrollView(this);
        sv.setBackgroundColor(C_BG);
        sv.setFillViewport(true);

        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(dp(16), dp(20), dp(16), dp(24));

        TextView title = new TextView(this);
        title.setText("FEED + Batch Runner");
        title.setTextColor(C_ACCENT);
        title.setTextSize(22);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        col.addView(title);

        TextView sub = new TextView(this);
        sub.setText("Processes posts in continuous batches of 50 with rotating comments.");
        sub.setTextColor(C_DIM);
        sub.setTextSize(12);
        sub.setPadding(0, dp(4), 0, dp(16));
        col.addView(sub);

        LinearLayout cfg = card();
        cfg.addView(label("BATCH SIZE (DEFAULT 50)"));
        etBatchSize = input("50");
        cfg.addView(etBatchSize);

        cfg.addView(label("BASE DELAY BETWEEN POSTS (SECONDS)"));
        etDelaySec = input("10");
        cfg.addView(etDelaySec);
        col.addView(cfg);
        col.addView(spacer(dp(14)));

        LinearLayout progCard = card();
        tvBatchStatus = new TextView(this);
        tvBatchStatus.setText("Idle \u2014 Batch 1 (0 / 50)");
        tvBatchStatus.setTextColor(C_TEXT);
        tvBatchStatus.setTextSize(15);
        tvBatchStatus.setTypeface(Typeface.DEFAULT_BOLD);
        progCard.addView(tvBatchStatus);

        progressBar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progressBar.setMax(50);
        progressBar.setProgress(0);
        LinearLayout.LayoutParams pbLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(10));
        pbLp.topMargin = dp(10);
        progressBar.setLayoutParams(pbLp);
        progCard.addView(progressBar);
        col.addView(progCard);
        col.addView(spacer(dp(14)));

        btnStart = button("Start 50-Post Batch", C_ACCENT);
        btnStart.setOnClickListener(v -> startBatch());
        col.addView(btnStart);
        col.addView(spacer(dp(10)));

        btnStop = button("Stop", C_RED);
        btnStop.setEnabled(false);
        btnStop.setAlpha(0.45f);
        btnStop.setOnClickListener(v -> stopBatch());
        col.addView(btnStop);
        col.addView(spacer(dp(14)));

        LinearLayout logCard = card();
        logCard.addView(label("LIVE ACTIVITY LOG"));
        tvLog = new TextView(this);
        tvLog.setText("Ready.\n");
        tvLog.setTextColor(C_DIM);
        tvLog.setTextSize(12);
        tvLog.setTypeface(Typeface.MONOSPACE);
        tvLog.setPadding(0, dp(6), 0, 0);
        logCard.addView(tvLog);
        col.addView(logCard);

        sv.addView(col);
        return sv;
    }

    private void startBatch() {
        try {
            batchSize = Math.max(1, Integer.parseInt(etBatchSize.getText().toString().trim()));
        } catch (Exception e) {
            batchSize = 50;
        }
        processedInBatch = 0;
        progressBar.setMax(batchSize);
        progressBar.setProgress(0);
        running = true;

        btnStart.setEnabled(false);
        btnStart.setAlpha(0.45f);
        btnStop.setEnabled(true);
        btnStop.setAlpha(1f);

        appendLog("=== Starting Batch #" + batchNumber + " (" + batchSize + " posts) ===");
        scheduleNextPost();
    }

    private void stopBatch() {
        running = false;
        handler.removeCallbacksAndMessages(null);
        btnStart.setEnabled(true);
        btnStart.setAlpha(1f);
        btnStop.setEnabled(false);
        btnStop.setAlpha(0.45f);
        tvBatchStatus.setText("Paused \u2014 Batch " + batchNumber + " (" + processedInBatch + " / " + batchSize + ")");
        appendLog("Stopped by user.");
    }

    private void scheduleNextPost() {
        if (!running) return;

        if (processedInBatch >= batchSize) {
            appendLog("=== Batch #" + batchNumber + " complete (" + totalProcessed + " total) ===");
            batchNumber++;
            processedInBatch = 0;
            progressBar.setProgress(0);
            tvBatchStatus.setText("Completed \u2014 Ready for Batch " + batchNumber);
            btnStart.setEnabled(true);
            btnStart.setAlpha(1f);
            btnStop.setEnabled(false);
            btnStop.setAlpha(0.45f);
            running = false;
            return;
        }

        int baseDelaySec;
        try {
            baseDelaySec = Math.max(1, Integer.parseInt(etDelaySec.getText().toString().trim()));
        } catch (Exception e) {
            baseDelaySec = 10;
        }

        long delayMs = (baseDelaySec * 1000L) + random.nextInt(3000);
        handler.postDelayed(() -> {
            if (!running) return;
            processedInBatch++;
            totalProcessed++;
            String comment = COMMENTS[commentIndex % COMMENTS.length];
            commentIndex++;

            progressBar.setProgress(processedInBatch);
            tvBatchStatus.setText("Running Batch " + batchNumber + " (" + processedInBatch + " / " + batchSize + ")");
            appendLog("[" + processedInBatch + "/" + batchSize + "] Post #" + totalProcessed
                    + " -> Like + Comment: \"" + comment + "\"");

            scheduleNextPost();
        }, delayMs);
    }

    private void appendLog(String line) {
        tvLog.append(line + "\n");
    }

    private LinearLayout card() {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setPadding(dp(16), dp(14), dp(16), dp(14));
        GradientDrawable g = new GradientDrawable();
        g.setColor(C_CARD);
        g.setCornerRadius(dp(16));
        g.setStroke(dp(1), C_BORDER);
        c.setBackground(g);
        return c;
    }

    private TextView label(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(C_DIM);
        tv.setTextSize(10);
        tv.setLetterSpacing(0.1f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setPadding(0, dp(6), 0, dp(4));
        return tv;
    }

    private EditText input(String def) {
        EditText et = new EditText(this);
        et.setText(def);
        et.setTextColor(C_TEXT);
        et.setTextSize(14);
        et.setPadding(dp(12), dp(8), dp(12), dp(8));
        GradientDrawable g = new GradientDrawable();
        g.setColor(0xFF080E1A);
        g.setCornerRadius(dp(10));
        g.setStroke(dp(1), C_BORDER);
        et.setBackground(g);
        return et;
    }

    private Button button(String text, int bg) {
        Button b = new Button(this);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextColor(C_TEXT);
        b.setTextSize(15);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        GradientDrawable g = new GradientDrawable();
        g.setColor(bg);
        g.setCornerRadius(dp(14));
        b.setBackground(g);
        b.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(50)));
        return b;
    }

    private View spacer(int h) {
        View v = new View(this);
        v.setLayoutParams(new LinearLayout.LayoutParams(1, h));
        return v;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
    }
}
