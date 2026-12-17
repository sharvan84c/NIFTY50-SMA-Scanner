package com.example.nifty50scanner;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Typeface;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {

    private static final String STATUS_URL =
        "https://raw.githubusercontent.com/sharvan84c/NIFTY50-SMA-Scanner/main/nifty50_current_status.csv";
    private static final String HISTORY_URL =
        "https://raw.githubusercontent.com/sharvan84c/NIFTY50-SMA-Scanner/main/nifty50_crossover_history.csv";

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private LinearLayout page;
    private TextView dataStatus;
    private TextView stockSummary;
    private TextView historySummary;
    private LinearLayout stockList;
    private LinearLayout historyList;
    private TextView refreshButton;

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

    private void addSpace(LinearLayout parent, int heightDp) {
        TextView space = new TextView(this);
        parent.addView(space, new LinearLayout.LayoutParams(1, dp(heightDp)));
    }

    private void addCard(LinearLayout parent, String heading, String detail) {
        TextView card = makeText(heading + "\n" + detail, 15, true);
        card.setPadding(dp(14), dp(12), dp(14), dp(12));
        card.setBackgroundColor(0xFFF0F4FA);
        parent.addView(card, new LinearLayout.LayoutParams(-1, -2));
    }

    private void addSectionTitle(LinearLayout parent, String title) {
        TextView heading = makeText(title, 18, true);
        heading.setPadding(0, dp(8), 0, dp(8));
        parent.addView(heading);
    }

    private void addDataRow(LinearLayout parent, String title, String detail, int number, int statusColor) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(dp(12), dp(10), dp(12), dp(10));
        row.setBackgroundColor(number % 2 == 0 ? 0xFFF5F7FA : Color.WHITE);

        TextView name = makeText(title, 14, true);
        row.addView(name);

        TextView info = makeText(detail, 12, false);
        info.setTextColor(statusColor);
        info.setPadding(0, dp(4), 0, 0);
        row.addView(info);

        parent.addView(row, new LinearLayout.LayoutParams(-1, -2));
        View divider = new View(this);
        divider.setBackgroundColor(0xFFE5EAF0);
        parent.addView(divider, new LinearLayout.LayoutParams(-1, dp(1)));
    }

    private String downloadCsv(String address) throws Exception {
        HttpURLConnection connection = (HttpURLConnection) new URL(address).openConnection();
        connection.setRequestMethod("GET");
        connection.setConnectTimeout(15000);
        connection.setReadTimeout(20000);
        connection.setUseCaches(false);
        connection.setRequestProperty("Cache-Control", "no-cache");
        try {
            int code = connection.getResponseCode();
            if (code != HttpURLConnection.HTTP_OK) {
                throw new Exception("Server response: " + code);
            }
            InputStream input = connection.getInputStream();
            BufferedReader reader = new BufferedReader(
                new InputStreamReader(input, StandardCharsets.UTF_8));
            StringBuilder result = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                result.append(line).append("\n");
            }
            reader.close();
            return result.toString();
        } finally {
            connection.disconnect();
        }
    }

    private List<String[]> parseCsv(String csv) {
        List<String[]> rows = new ArrayList<>();
        String[] lines = csv.split("\\r?\\n");
        for (String line : lines) {
            if (line.trim().isEmpty()) continue;
            List<String> cells = new ArrayList<>();
            StringBuilder cell = new StringBuilder();
            boolean quoted = false;
            for (int i = 0; i < line.length(); i++) {
                char ch = line.charAt(i);
                if (ch == '"') {
                    if (quoted && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        cell.append('"');
                        i++;
                    } else {
                        quoted = !quoted;
                    }
                } else if (ch == ',' && !quoted) {
                    cells.add(cell.toString().trim());
                    cell.setLength(0);
                } else {
                    cell.append(ch);
                }
            }
            cells.add(cell.toString().trim());
            rows.add(cells.toArray(new String[0]));
        }
        return rows;
    }

    private int columnIndex(String[] header, String name) {
        for (int i = 0; i < header.length; i++) {
            if (header[i].trim().equalsIgnoreCase(name)) return i;
        }
        return -1;
    }

    private String value(String[] row, int index) {
        return index >= 0 && index < row.length ? row[index] : "";
    }

    private void loadReports() {
        refreshButton.setText("Downloading latest GitHub data...");
        refreshButton.setEnabled(false);
        dataStatus.setText("Connecting to GitHub...");
        executor.execute(() -> {
            try {
                String statusCsv = downloadCsv(STATUS_URL);
                String historyCsv = downloadCsv(HISTORY_URL);
                List<String[]> statusRows = parseCsv(statusCsv);
                List<String[]> historyRows = parseCsv(historyCsv);

                if (statusRows.size() < 2 || historyRows.isEmpty()) {
                    throw new Exception("CSV reports are empty. Please try again later.");
                }

                String[] statusHeader = statusRows.get(0);
                String[] historyHeader = historyRows.get(0);
                int sSymbol = columnIndex(statusHeader, "Symbol");
                int sCandle = columnIndex(statusHeader, "LatestCandle");
                int sClose = columnIndex(statusHeader, "Close");
                int sSma20 = columnIndex(statusHeader, "SMA20");
                int sSma100 = columnIndex(statusHeader, "SMA100");
                int sTrend = columnIndex(statusHeader, "Trend");

                int hSymbol = columnIndex(historyHeader, "Symbol");
                int hDate = columnIndex(historyHeader, "DateTime");
                int hClose = columnIndex(historyHeader, "Close");
                int hSignal = columnIndex(historyHeader, "Signal");

                if (sSymbol < 0 || sTrend < 0 || sClose < 0 ||
                    sSma20 < 0 || sSma100 < 0 || hSymbol < 0 ||
                    hDate < 0 || hSignal < 0) {
                    throw new Exception("CSV column format is not recognised.");
                }

                int bullish = 0;
                int bearish = 0;
                for (int i = 1; i < statusRows.size(); i++) {
                    String trend = value(statusRows.get(i), sTrend);
                    if ("BULLISH".equalsIgnoreCase(trend)) bullish++;
                    if ("BEARISH".equalsIgnoreCase(trend)) bearish++;
                }

                final int totalBullish = bullish;
                final int totalBearish = bearish;
                final List<String[]> finalStatusRows = statusRows;
                final List<String[]> finalHistoryRows = historyRows;
                final int fsSymbol = sSymbol, fsCandle = sCandle, fsClose = sClose;
                final int fsSma20 = sSma20, fsSma100 = sSma100, fsTrend = sTrend;
                final int fhSymbol = hSymbol, fhDate = hDate, fhClose = hClose, fhSignal = hSignal;

                runOnUiThread(() -> {
                    stockList.removeAllViews();
                    historyList.removeAllViews();

                    for (int i = 1; i < finalStatusRows.size(); i++) {
                        String[] row = finalStatusRows.get(i);
                        String symbol = value(row, fsSymbol);
                        String trend = value(row, fsTrend);
                        String detail = "Trend: " + trend +
                            "   |   Close: " + value(row, fsClose) +
                            "\nSMA 20: " + value(row, fsSma20) +
                            "   |   SMA 100: " + value(row, fsSma100) +
                            "\nCandle: " + value(row, fsCandle);
                        int color = "BULLISH".equalsIgnoreCase(trend) ? 0xFF16803C :
                            ("BEARISH".equalsIgnoreCase(trend) ? 0xFFB42318 : 0xFF667085);
                        addDataRow(stockList, symbol, detail, i, color);
                    }

                    int historyCount = finalHistoryRows.size() - 1;
                    int first = Math.max(1, finalHistoryRows.size() - 31);
                    int displayNumber = 0;
                    for (int i = finalHistoryRows.size() - 1; i >= first; i--) {
                        String[] row = finalHistoryRows.get(i);
                        String signal = value(row, fhSignal);
                        String detail = value(row, fhDate) +
                            "   |   " + signal +
                            "\nClose: " + value(row, fhClose);
                        int color = signal.toUpperCase().contains("BUY") ? 0xFF16803C :
                            (signal.toUpperCase().contains("SELL") ? 0xFFB42318 : 0xFF667085);
                        addDataRow(historyList, value(row, fhSymbol), detail, displayNumber++, color);
                    }

                    String candle = value(finalStatusRows.get(1), fsCandle);
                    stockSummary.setText("Stocks loaded: " + (finalStatusRows.size() - 1) +
                        "   |   BULLISH: " + totalBullish + "   |   BEARISH: " + totalBearish);
                    historySummary.setText("Total crossover records: " + historyCount +
                        "   |   Showing latest " + Math.min(30, historyCount));
                    dataStatus.setText("CONNECTED • GitHub data loaded\nLatest candle: " + candle);
                    refreshButton.setText("REFRESH DATA");
                    refreshButton.setEnabled(true);
                });

            } catch (Exception error) {
                runOnUiThread(() -> {
                    dataStatus.setText("DATA LOAD FAILED\n" + error.getMessage());
                    refreshButton.setText("TRY AGAIN");
                    refreshButton.setEnabled(true);
                });
            }
        });
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ScrollView scroll = new ScrollView(this);
        page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(18), dp(22), dp(18), dp(24));
        page.setBackgroundColor(Color.WHITE);
        scroll.addView(page);

        TextView title = makeText("NIFTY 50", 28, true);
        title.setTextColor(0xFF123B70);
        page.addView(title);

        TextView subtitle = makeText("SMA Crossover Scanner", 18, true);
        subtitle.setPadding(0, dp(4), 0, dp(16));
        page.addView(subtitle);

        addCard(page, "STRATEGY", "15-minute candles  •  SMA 20 / SMA 100");
        addSpace(page, 8);

        dataStatus = makeText("CONNECTING • Loading data from GitHub...", 14, true);
        dataStatus.setPadding(dp(12), dp(12), dp(12), dp(12));
        dataStatus.setBackgroundColor(0xFFF0F4FA);
        page.addView(dataStatus);
        addSpace(page, 8);

        refreshButton = makeText("REFRESH DATA", 14, true);
        refreshButton.setTextColor(Color.WHITE);
        refreshButton.setGravity(Gravity.CENTER);
        refreshButton.setPadding(dp(12), dp(13), dp(12), dp(13));
        refreshButton.setBackgroundColor(0xFF123B70);
        refreshButton.setOnClickListener(v -> loadReports());
        page.addView(refreshButton);
        addSpace(page, 14);

        addSectionTitle(page, "CURRENT STOCK STATUS");
        stockSummary = makeText("Waiting for data...", 13, false);
        page.addView(stockSummary);
        stockList = new LinearLayout(this);
        stockList.setOrientation(LinearLayout.VERTICAL);
        page.addView(stockList);

        addSpace(page, 18);
        addSectionTitle(page, "CROSSOVER HISTORY");
        historySummary = makeText("Waiting for data...", 13, false);
        page.addView(historySummary);
        historyList = new LinearLayout(this);
        historyList.setOrientation(LinearLayout.VERTICAL);
        page.addView(historyList);

        addSpace(page, 16);
        TextView note = makeText(
            "Data is downloaded from the project's public GitHub CSV reports. Reports update only when the PC scanner uploads new data; this is not a live market feed. No trades or orders are placed.",
            12, false);
        note.setTextColor(0xFF596579);
        page.addView(note);

        TextView footer = makeText("Version 1.3 • GitHub Auto-Refresh", 12, false);
        footer.setTextColor(0xFF7B8494);
        footer.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams footerParams = new LinearLayout.LayoutParams(-1, -2);
        footerParams.topMargin = dp(20);
        page.addView(footer, footerParams);

        setContentView(scroll);
        loadReports();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdownNow();
    }
}
