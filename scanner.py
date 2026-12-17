#!/usr/bin/env python3
"""
NIFTY 50 SMA 20/100 crossover scanner - Phase 1 (CSV/historical data only).

Put one CSV per symbol in ./data/ with at least these columns:
Date,Close
Optional columns such as Open,High,Low,Volume are ignored.

This script does not fetch live market data or place orders. It treats each
CSV row as a completed candle; only run it on data containing closed candles.
"""
from __future__ import annotations

import csv
from dataclasses import dataclass
from pathlib import Path
from typing import Optional

DATA_DIR = Path("data")
OUTPUT_FILE = Path("signal_history.csv")
FAST_SMA = 20
SLOW_SMA = 100


@dataclass
class Candle:
    date: str
    close: float


def read_candles(path: Path) -> list[Candle]:
    candles: list[Candle] = []
    with path.open("r", newline="", encoding="utf-8-sig") as handle:
        reader = csv.DictReader(handle)
        if not reader.fieldnames or not {"Date", "Close"}.issubset(reader.fieldnames):
            raise ValueError("CSV must contain Date and Close columns")
        for row in reader:
            try:
                date = (row.get("Date") or "").strip()
                close = float(row["Close"])
                if date and close > 0:
                    candles.append(Candle(date, close))
            except (TypeError, ValueError):
                continue
    candles.sort(key=lambda candle: candle.date)
    return candles


def sma(values: list[float], period: int) -> Optional[float]:
    if len(values) < period:
        return None
    return sum(values[-period:]) / period


def find_crossovers(symbol: str, candles: list[Candle]) -> list[dict[str, str]]:
    signals: list[dict[str, str]] = []
    closes: list[float] = []
    previous_fast: Optional[float] = None
    previous_slow: Optional[float] = None

    for candle in candles:
        closes.append(candle.close)
        current_fast = sma(closes, FAST_SMA)
        current_slow = sma(closes, SLOW_SMA)

        if current_fast is not None and current_slow is not None:
            if previous_fast is not None and previous_slow is not None:
                signal = ""
                if previous_fast <= previous_slow and current_fast > current_slow:
                    signal = "BUY"
                elif previous_fast >= previous_slow and current_fast < current_slow:
                    signal = "SELL"

                if signal:
                    signals.append({
                        "Date": candle.date,
                        "Symbol": symbol,
                        "Signal": signal,
                        "Close": f"{candle.close:.2f}",
                        "SMA_20": f"{current_fast:.2f}",
                        "SMA_100": f"{current_slow:.2f}",
                    })

            previous_fast = current_fast
            previous_slow = current_slow

    return signals


def main() -> None:
    if not DATA_DIR.exists():
        DATA_DIR.mkdir(parents=True)
        print("Created ./data folder. Add one CSV file per stock (Date,Close columns), then run again.")
        return

    files = sorted(DATA_DIR.glob("*.csv"))
    if not files:
        print("No CSV files found in ./data. Add historical candle CSV files first.")
        return

    all_signals: list[dict[str, str]] = []
    for path in files:
        symbol = path.stem.upper()
        try:
            candles = read_candles(path)
            if len(candles) < SLOW_SMA + 1:
                print(f"{symbol}: need at least {SLOW_SMA + 1} candles; found {len(candles)}.")
                continue
            signals = find_crossovers(symbol, candles)
            all_signals.extend(signals)
            latest = signals[-1] if signals else None
            if latest:
                print(f"{symbol}: latest crossover {latest['Signal']} on {latest['Date']}")
            else:
                print(f"{symbol}: no crossover found in supplied data.")
        except (OSError, ValueError) as error:
            print(f"{symbol}: skipped - {error}")

    all_signals.sort(key=lambda item: (item["Date"], item["Symbol"]))
    fieldnames = ["Date", "Symbol", "Signal", "Close", "SMA_20", "SMA_100"]
    with OUTPUT_FILE.open("w", newline="", encoding="utf-8") as handle:
        writer = csv.DictWriter(handle, fieldnames=fieldnames)
        writer.writeheader()
        writer.writerows(all_signals)

    print(f"\nSaved {len(all_signals)} crossover signal(s) to {OUTPUT_FILE}.")


if __name__ == "__main__":
    main()
