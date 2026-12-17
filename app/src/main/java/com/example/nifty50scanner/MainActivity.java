package com.example.nifty50scanner;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Typeface;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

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

    private void addCard(LinearLayout page, String heading, String detail) {
        TextView card = makeText(heading + "\n" + detail, 16, true);
        card.setTextColor(0xFF172033);
        card.setPadding(dp(16), dp(16), dp(16), dp(16));
        card.setBackgroundColor(0xFFF0F4FA);
        page.addView(card);
    }

    // SMA = average of the latest N completed candle closing prices.
    private double sma(List<Double> closes, int endExclusive, int period) {
        if (endExclusive < period) return Double.NaN;
        double total = 0;
        for (int i = endExclusive - period; i < endExclusive; i++) {
            total += closes.get(i);
        }
        return total / period;
    }

    // Clearly labelled local TEST data. This is not a market-data feed.
    private List<Double> makeTestCloses() {
        List<Double> closes = new ArrayList<>();
        for (int i = 0; i < 180; i++) {
            double trend;
            if (i < 90) {
                trend = 2500.0 - (i * 0.85);
            } else {
                trend = 2500.0 - (90 * 0.85) + ((i - 90) * 1.65);
            }
            double smallWave = 3.0 * Math.sin(i * 0.37);
            closes.add(trend + smallWave);
        }
        return closes;
    }

    private String findLatestSignal(List<Double> closes) {
        String latest = "No crossover found in test candles";
        for (int end = 101; end <= closes.size(); end++) {
            double previous20 = sma(closes, end - 1, 20);
            double previous100 = sma(closes, end - 1, 100);
            double current20 = sma(closes, end, 20);
            double current100 = sma(closes, end, 100);

            if (previous20 <= previous100 && current20 > current100) {
                latest = "BUY • TEST candle " + end;
            } else if (previous20 >= previous100 && current20 < current100) {
                latest = "SELL • TEST candle " + end;
            }
        }
        return latest;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        List<Double> closes = makeTestCloses();
        double lastSma20 = sma(closes, closes.size(), 20);
        double lastSma100 = sma(closes, closes.size(), 100);
        String latestSignal = findLatestSignal(closes);

        ScrollView scroll = new ScrollView(this);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(20), dp(28), dp(20), dp(24));
        page.setBackgroundColor(0xFFFFFFFF);
        scroll.addView(page);

        TextView title = makeText("NIFTY 50", 28, true);
        title.setTextColor(0xFF123B70);
        page.addView(title);

        TextView subtitle = makeText("SMA Crossover Scanner", 18, true);
        subtitle.setPadding(0, dp(4), 0, dp(20));
        page.addView(subtitle);

        addCard(page, "STRATEGY", "15-minute candles  •  SMA 20 / SMA 100");
        addSpace(page, 12);
        addCard(page, "DATA STATUS", "TEST DATA ONLY • Not connected to market");
        addSpace(page, 12);
        addCard(page, "CANDLES PROCESSED", String.valueOf(closes.size()));
        addSpace(page, 12);
        addCard(page, "LATEST SMA 20", String.format(Locale.US, "%.2f", lastSma20));
        addSpace(page, 12);
        addCard(page, "LATEST SMA 100", String.format(Locale.US, "%.2f", lastSma100));
        addSpace(page, 12);
        addCard(page, "LATEST CROSSOVER", latestSignal);

        TextView note = makeText(
                "SMA calculation engine test is running on generated sample closing prices. These are not live NIFTY 50 prices. Signals are for software testing only. No trades or orders are placed.",
                14, false);
        note.setTextColor(0xFF596579);
        note.setPadding(0, dp(20), 0, 0);
        page.addView(note);

        TextView footer = makeText("Version 1.1 • Phase 2: SMA engine test", 12, false);
        footer.setTextColor(0xFF7B8494);
        footer.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams footerParams =
                new LinearLayout.LayoutParams(-1, -2);
        footerParams.topMargin = dp(24);
        page.addView(footer, footerParams);

        setContentView(scroll);
    }

    private void addSpace(LinearLayout parent, int heightDp) {
        TextView space = new TextView(this);
        parent.addView(space, new LinearLayout.LayoutParams(1, dp(heightDp)));
    }
}
