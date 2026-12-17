package com.example.nifty50scanner;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Typeface;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.Locale;

public class MainActivity extends Activity {

    private final String[][] stocks = {
        {"Adani Enterprises", "ADANIENT"},
        {"Adani Ports", "ADANIPORTS"},
        {"Apollo Hospitals", "APOLLOHOSP"},
        {"Asian Paints", "ASIANPAINT"},
        {"Axis Bank", "AXISBANK"},
        {"Bajaj Auto", "BAJAJ-AUTO"},
        {"Bajaj Finance", "BAJFINANCE"},
        {"Bajaj Finserv", "BAJAJFINSV"},
        {"Bharat Electronics", "BEL"},
        {"Bharti Airtel", "BHARTIARTL"},
        {"BSE", "BSE"},
        {"Cipla", "CIPLA"},
        {"Coal India", "COALINDIA"},
        {"Dr. Reddy's Laboratories", "DRREDDY"},
        {"Eicher Motors", "EICHERMOT"},
        {"Eternal", "ETERNAL"},
        {"Grasim Industries", "GRASIM"},
        {"HCL Technologies", "HCLTECH"},
        {"HDFC Bank", "HDFCBANK"},
        {"HDFC Life", "HDFCLIFE"},
        {"Hindalco Industries", "HINDALCO"},
        {"Hindustan Unilever", "HINDUNILVR"},
        {"ICICI Bank", "ICICIBANK"},
        {"ITC", "ITC"},
        {"Infosys", "INFY"},
        {"InterGlobe Aviation", "INDIGO"},
        {"JSW Steel", "JSWSTEEL"},
        {"Jio Financial Services", "JIOFIN"},
        {"Kotak Mahindra Bank", "KOTAKBANK"},
        {"Larsen & Toubro", "LT"},
        {"Mahindra & Mahindra", "M&M"},
        {"Maruti Suzuki", "MARUTI"},
        {"Max Healthcare", "MAXHEALTH"},
        {"NTPC", "NTPC"},
        {"Nestle India", "NESTLEIND"},
        {"ONGC", "ONGC"},
        {"Power Grid", "POWERGRID"},
        {"Reliance Industries", "RELIANCE"},
        {"SBI Life Insurance", "SBILIFE"},
        {"Shriram Finance", "SHRIRAMFIN"},
        {"State Bank of India", "SBIN"},
        {"Sun Pharmaceutical", "SUNPHARMA"},
        {"Tata Consultancy Services", "TCS"},
        {"Tata Consumer Products", "TATACONSUM"},
        {"Tata Motors Passenger Vehicles", "TMPV"},
        {"Tata Steel", "TATASTEEL"},
        {"Tech Mahindra", "TECHM"},
        {"Titan Company", "TITAN"},
        {"Trent", "TRENT"},
        {"UltraTech Cement", "ULTRACEMCO"}
    };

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
        card.setPadding(dp(16), dp(14), dp(16), dp(14));
        card.setBackgroundColor(0xFFF0F4FA);
        page.addView(card);
    }

    private void addSpace(LinearLayout parent, int heightDp) {
        TextView space = new TextView(this);
        parent.addView(space, new LinearLayout.LayoutParams(1, dp(heightDp)));
    }

    private void addStockRow(LinearLayout list, int number, String name, String symbol) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(dp(14), dp(10), dp(14), dp(10));
        row.setBackgroundColor(number % 2 == 0 ? 0xFFF5F7FA : 0xFFFFFFFF);

        TextView stockName = makeText(number + ". " + name, 15, true);
        row.addView(stockName);

        TextView details = makeText(symbol + "     •     WAITING FOR DATA", 12, false);
        details.setTextColor(0xFF667085);
        details.setPadding(0, dp(3), 0, 0);
        row.addView(details);

        list.addView(row, new LinearLayout.LayoutParams(-1, -2));
        ViewDivider divider = new ViewDivider(this);
        list.addView(divider, new LinearLayout.LayoutParams(-1, dp(1)));
    }

    private class ViewDivider extends android.view.View {
        ViewDivider(Activity activity) {
            super(activity);
            setBackgroundColor(0xFFE5EAF0);
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ScrollView scroll = new ScrollView(this);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(18), dp(24), dp(18), dp(24));
        page.setBackgroundColor(0xFFFFFFFF);
        scroll.addView(page);

        TextView title = makeText("NIFTY 50", 28, true);
        title.setTextColor(0xFF123B70);
        page.addView(title);

        TextView subtitle = makeText("SMA Crossover Scanner", 18, true);
        subtitle.setPadding(0, dp(4), 0, dp(18));
        page.addView(subtitle);

        addCard(page, "PHASE 3 • STOCK WATCHLIST", "50 NIFTY 50 constituents");
        addSpace(page, 10);
        addCard(page, "STRATEGY", "15-minute candles  •  SMA 20 / SMA 100");
        addSpace(page, 10);
        addCard(page, "DATA STATUS", "NOT CONNECTED • Waiting for market-data integration");
        addSpace(page, 10);
        addCard(page, "SCANNER STATUS", "0 scanned • 50 waiting for data");
        addSpace(page, 16);

        TextView listTitle = makeText("NIFTY 50 STOCKS", 18, true);
        listTitle.setPadding(0, 0, 0, dp(8));
        page.addView(listTitle);

        LinearLayout stockList = new LinearLayout(this);
        stockList.setOrientation(LinearLayout.VERTICAL);
        stockList.setBackgroundColor(0xFFFFFFFF);
        page.addView(stockList);

        for (int i = 0; i < stocks.length; i++) {
            addStockRow(stockList, i + 1, stocks[i][0], stocks[i][1]);
        }

        TextView note = makeText(
            "This phase adds the 50-stock watchlist only. No live prices or 15-minute candles are being received yet, so BUY/SELL signals are not calculated for these stocks. The earlier SMA engine test used generated sample data only. No trades or orders are placed.",
            13, false);
        note.setTextColor(0xFF596579);
        note.setPadding(0, dp(18), 0, 0);
        page.addView(note);

        TextView footer = makeText("Version 1.2 • Phase 3: NIFTY 50 watchlist", 12, false);
        footer.setTextColor(0xFF7B8494);
        footer.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams footerParams = new LinearLayout.LayoutParams(-1, -2);
        footerParams.topMargin = dp(22);
        page.addView(footer, footerParams);

        setContentView(scroll);
    }
}
