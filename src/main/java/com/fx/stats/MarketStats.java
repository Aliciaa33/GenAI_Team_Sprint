package com.fx.stats;

import java.time.LocalDate;

/** One-call operational summary of the seeded market data. */
public record MarketStats(long totalTransfers, String busiestCurrency, LocalDate latestRateDate) {
}
