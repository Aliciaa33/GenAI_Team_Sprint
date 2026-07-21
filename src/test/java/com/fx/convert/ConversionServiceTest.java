package com.fx.convert;

import com.fx.rates.RateRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class ConversionServiceTest {

    private final ConversionService service = new ConversionService(mock(RateRepository.class));

    @Test
    void appliesMinimumFeeFloorBelowOnePercent() {
        assertThat(service.calculateFee(new BigDecimal("99.00"))).isEqualByComparingTo("1.00");
    }

    @Test
    void appliesCheckpointFeeForOneHundred() {
        assertThat(service.calculateFee(new BigDecimal("100.00"))).isEqualByComparingTo("1.00");
    }

    @Test
    void keepsLowTierBelowOneThousand() {
        assertThat(service.calculateFee(new BigDecimal("999.99"))).isEqualByComparingTo("10.00");
    }

    @Test
    void switchesToMidTierAtOneThousand() {
        assertThat(service.calculateFee(new BigDecimal("1000.00"))).isEqualByComparingTo("5.00");
    }

    @Test
    void appliesCheckpointFeeForFiveThousand() {
        assertThat(service.calculateFee(new BigDecimal("5000.00"))).isEqualByComparingTo("25.00");
    }

    @Test
    void roundsMidTierAtNineThousandNineHundredNinetyNine() {
        assertThat(service.calculateFee(new BigDecimal("9999.00"))).isEqualByComparingTo("50.00");
    }

    @Test
    void switchesToHighTierAtTenThousand() {
        assertThat(service.calculateFee(new BigDecimal("10000.00"))).isEqualByComparingTo("25.00");
    }
}