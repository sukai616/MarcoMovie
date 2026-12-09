package com.pilipala.marcomovie;

import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.os.Build;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

/** 列表底部统一的加载更多状态条：加载中转圈、失败可点重试、到底提示。 */
final class LoadMoreFooter {
    static final int HIDDEN = 0, LOADING = 1, FAILED = 2, END = 3;

    final LinearLayout view;
    private final ProgressBar spinner;
    private final TextView label;
    private Runnable retry;
    private int state = HIDDEN;

    LoadMoreFooter(MainActivity a) {
        MobileTheme.Palette p = MobileTheme.of(a);
        view = new LinearLayout(a);
        view.setOrientation(LinearLayout.HORIZONTAL);
        view.setGravity(Gravity.CENTER);
        view.setPadding(a.dp(16), a.dp(14), a.dp(16), a.dp(14));
        spinner = new ProgressBar(a, null, android.R.attr.progressBarStyleSmall);
        spinner.setIndeterminate(true);
        if (Build.VERSION.SDK_INT >= 21) {
            spinner.setIndeterminateTintList(ColorStateList.valueOf(p.accent));
        }
        LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(a.dp(18), a.dp(18));
        sLp.rightMargin = a.dp(8);
        view.addView(spinner, sLp);
        label = a.text("", 13f, p.textSecondary);
        label.setTypeface(null, Typeface.BOLD);
        view.addView(label);
        view.setOnClickListener(
                v -> {
                    if (state == FAILED && retry != null) retry.run();
                });
        view.setVisibility(View.GONE);
    }

    void setRetry(Runnable r) {
        retry = r;
    }

    int state() {
        return state;
    }

    void loading() {
        show(LOADING, "正在加载…", true);
    }

    void failed(String reason) {
        String r = reason == null || reason.trim().isEmpty() ? "加载失败" : reason.trim();
        show(FAILED, r + "，点击重试", false);
    }

    void end() {
        show(END, "没有更多了", false);
    }

    void hide() {
        state = HIDDEN;
        view.setVisibility(View.GONE);
    }

    private void show(int s, String text, boolean spin) {
        state = s;
        label.setText(text);
        spinner.setVisibility(spin ? View.VISIBLE : View.GONE);
        view.setClickable(s == FAILED);
        if (view.getVisibility() != View.VISIBLE) {
            view.setAlpha(0f);
            view.setVisibility(View.VISIBLE);
            view.animate().alpha(1f).setDuration(180).start();
        }
    }
}
