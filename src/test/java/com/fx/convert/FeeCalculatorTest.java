package com.fx.convert;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class FeeCalculatorTest {

    private final FeeCalculator calculator = new FeeCalculator();

    @Test
    void appliesTheMinimumFeeFloor() {
        assertThat(calculator.calculate(new BigDecimal("99"))).isEqualByComparingTo("1.00");
    }

    @Test
    void calculatesTheRetailTierCheckpoint() {
        assertThat(calculator.calculate(new BigDecimal("100"))).isEqualByComparingTo("1.00");
        assertThat(calculator.calculate(new BigDecimal("999.99"))).isEqualByComparingTo("10.00");
    }

    @Test
    void appliesTheMiddleTierAtItsEdges() {
        assertThat(calculator.calculate(new BigDecimal("1000"))).isEqualByComparingTo("5.00");
        assertThat(calculator.calculate(new BigDecimal("5000"))).isEqualByComparingTo("25.00");
        assertThat(calculator.calculate(new BigDecimal("9999"))).isEqualByComparingTo("50.00");
    }

    @Test
    void appliesTheHighestAmountTierAtItsLowerEdge() {
        assertThat(calculator.calculate(new BigDecimal("10000"))).isEqualByComparingTo("25.00");
    }
}
