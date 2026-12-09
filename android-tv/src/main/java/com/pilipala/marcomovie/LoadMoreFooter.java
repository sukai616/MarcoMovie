package com.pilipala.marcomovie;

import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.os.Build;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

/** TV 端列表底部统一加载状态条：加载中转圈、失败提示、到底提示。 */
final class LoadMoreFooter {
    static final int HIDDEN = 0, LOADING = 1, FAILED = 2, END = 3;

    final LinearLayout view;
    private final ProgressBar spinner;
    private final TextView label;
    private int state = HIDDEN;

    LoadMoreFooter(MainActivity a) {
        view = new LinearLayout(a);
        view.setOrientation(LinearLayout.HORIZONTAL);
        view.setGravity(Gravity.CENTER);
        view.setPadding(a.dp(16), a.dp(12), a.dp(16), a.dp(12));
        spinner = new ProgressBar(a, null, android.R.attr.progressBarStyleSmall);
        spinner.setIndeterminate(true);
        if (Build.VERSION.SDK_INT >= 21) {
            spinner.setIndeterminateTintList(ColorStateList.valueOf(TvV17Theme.TEXT));
        }
        LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(a.dp(18), a.dp(18));
        sLp.rightMargin = a.dp(8);
        view.addView(spinner, sLp);
        label = a.text("", 13f, TvV17Theme.MUTED);
        label.setTypeface(null, Typeface.BOLD);
        view.addView(label);
        view.setFocusable(false);
        view.setVisibility(View.GONE);
    }

    int state() {
        return state;
    }

    void loading() {
        show(LOADING, "正在加载…", true);
    }

    void failed(String reason) {
        String r = reason == null || reason.trim().isEmpty() ? "加载失败" : reason.trim();
        show(FAILED, r, false);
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
        if (view.getVisibility() != View.VISIBLE) {
            view.setAlpha(0f);
            view.setVisibility(View.VISIBLE);
            view.animate().alpha(1f).setDuration(180).start();
        }
    }
}
