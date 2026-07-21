package com.fx.convert;

import java.math.BigDecimal;

public record ConversionResult(
        String base,
        String quote,
        BigDecimal amount,
        BigDecimal rate,
        BigDecimal converted,
        BigDecimal fee,
        BigDecimal total) {
}