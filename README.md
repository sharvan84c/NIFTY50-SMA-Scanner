# NIFTY50-SMA-Scanner

A Phase 1, historical-CSV-based scanner for NIFTY 50 stocks using 15-minute candles and SMA 20 / SMA 100 crossovers.

## Strategy
- **BUY:** SMA 20 crosses from at/below SMA 100 to above SMA 100.
- **SELL:** SMA 20 crosses from at/above SMA 100 to below SMA 100.
- A signal is recorded only when both moving averages can be calculated for a completed candle.
- This project generates signals only. It does not place orders.

## Phase 1 status
- CSV-based historical scanner: available in `scanner.py`.
- Live market data: not connected yet.
- Dashboard and backtesting: planned.

## Run locally
1. Install Python 3.10 or newer.
2. Create a folder named `data` beside `scanner.py`.
3. Add one CSV file per stock, for example `RELIANCE.csv`.
4. Each CSV must contain `Date` and `Close` columns. Use one row per completed 15-minute candle and include at least 101 candles.
5. Run:

```bash
python scanner.py
```

The scanner prints each stock's latest crossover and writes all detected crossovers to `signal_history.csv`.

## Important limitations
- Phase 1 does not download prices or provide live/intraday signals.
- CSV rows are assumed to represent completed candles. Do not include an unfinished candle.
- Validate results against a trusted charting/data source before using them for any decision.
- This is a technical learning project, not investment advice.
