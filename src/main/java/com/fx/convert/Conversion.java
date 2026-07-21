package com.fx.convert;

import java.math.BigDecimal;

/** The result of converting one amount at the latest available rate. */
public record Conversion(
        BigDecimal amount,
        BigDecimal rate,
        BigDecimal converted,
        BigDecimal fee,
        BigDecimal total) {
}
