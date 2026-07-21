package com.fx.rates;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * The latest rate for one currency pair (base -> quote).
 * Mirrors the `com.fx.sample.Currency` shape: a plain record, no JPA.
 */
public record Rate(String base, String quote, BigDecimal rate, LocalDate rateDate) {
}
