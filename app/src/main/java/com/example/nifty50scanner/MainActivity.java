package com.example.nifty50scanner;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Typeface;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private TextView makeText(String text, float size, boolean bold) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextSize(size);
        view.setTextColor(0xFF172033);
        if (bold) view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return view;
    }

    private TextView makeCard(String heading, String detail) {
        TextView card = makeText(heading + "\n" + detail, 16, true);
        card.setTextColor(0xFF172033);
        card.setPadding(dp(16), dp(16), dp(16), dp(16));
        card.setBackgroundColor(0xFFF0F4FA);
        return card;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(20), dp(28), dp(20), dp(20));
        page.setBackgroundColor(0xFFFFFFFF);

        TextView title = makeText("NIFTY 50", 28, true);
        title.setTextColor(0xFF123B70);
        page.addView(title);

        TextView subtitle = makeText("SMA Crossover Scanner", 18, true);
        subtitle.setPadding(0, dp(4), 0, dp(20));
        page.addView(subtitle);

        page.addView(makeCard("STRATEGY", "15-minute candles  •  SMA 20 / SMA 100"));
        addSpace(page, 12);
        page.addView(makeCard("BUY SIGNALS", "0"));
        addSpace(page, 12);
        page.addView(makeCard("SELL SIGNALS", "0"));
        addSpace(page, 12);
        page.addView(makeCard("DATA STATUS", "Not connected yet"));

        TextView note = makeText(
                "App setup is ready. Live market data and the scanner engine will be added in the next phase. No trades or orders are placed by this app.",
                14, false);
        note.setTextColor(0xFF596579);
        note.setPadding(0, dp(20), 0, 0);
        page.addView(note);

        TextView footer = makeText("Version 1.0 • Phase 1: Android app shell", 12, false);
        footer.setTextColor(0xFF7B8494);
        footer.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams footerParams =
                new LinearLayout.LayoutParams(-1, -2);
        footerParams.topMargin = dp(24);
        page.addView(footer, footerParams);

        setContentView(page);
    }

    private void addSpace(LinearLayout parent, int heightDp) {
        TextView space = new TextView(this);
        parent.addView(space, new LinearLayout.LayoutParams(1, dp(heightDp)));
    }
}
