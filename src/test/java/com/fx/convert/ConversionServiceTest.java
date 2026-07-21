package com.fx.convert;

import com.fx.rates.Rate;
import com.fx.rates.RateRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ConversionServiceTest {

    @Mock
    RateRepository rates;

    @InjectMocks
    ConversionService service;

    @Test
    void convertsUsingTheLatestRate() {
        when(rates.findLatest()).thenReturn(List.of(
                new Rate("EUR", "USD", new BigDecimal("1.0818"), LocalDate.of(2026, 1, 12))));

        Conversion result = service.convert("EUR", "USD", new BigDecimal("100"));

        assertThat(result.converted()).isEqualByComparingTo("108.18");
        assertThat(result.fee()).isEqualByComparingTo("1.00");
        assertThat(result.total()).isEqualByComparingTo("101.00");
    }

    @Test
    void rejectsZeroAndNegativeAmounts() {
        assertThatThrownBy(() -> service.convert("EUR", "USD", BigDecimal.ZERO))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("amount must be greater than zero");
        assertThatThrownBy(() -> service.convert("EUR", "USD", new BigDecimal("-1")))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void reportsAnUnknownPairSeparatelyFromBadInput() {
        when(rates.findLatest()).thenReturn(List.of());

        assertThatThrownBy(() -> service.convert("EUR", "XXX", new BigDecimal("100")))
                .isInstanceOf(UnknownCurrencyPairException.class)
                .hasMessage("rate not found for EUR/XXX");
    }
}
