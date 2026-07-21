package com.fx.history;

import java.math.BigDecimal;
import java.time.LocalDate;

/** One dated point in a currency pair's rate history. */
public record RateHistory(BigDecimal rate, LocalDate rateDate) {
}
