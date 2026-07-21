package com.fx.convert;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Retail conversion fees, calculated in the base-currency amount. */
public class FeeCalculator {

    private static final BigDecimal ONE_THOUSAND = new BigDecimal("1000");
    private static final BigDecimal TEN_THOUSAND = new BigDecimal("10000");
    private static final BigDecimal MINIMUM_FEE = new BigDecimal("1.00");

    public BigDecimal calculate(BigDecimal amount) {
        BigDecimal percentage = amount.compareTo(ONE_THOUSAND) < 0
                ? new BigDecimal("0.01")
                : amount.compareTo(TEN_THOUSAND) < 0
                ? new BigDecimal("0.005")
                : new BigDecimal("0.0025");

        BigDecimal calculated = amount.multiply(percentage).setScale(2, RoundingMode.HALF_UP);
        return calculated.max(MINIMUM_FEE);
    }
}
