package com.fx.convert;

import com.fx.rates.RateNotFoundException;
import com.fx.rates.RateRepository;
import com.fx.rates.RateView;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;

@Service
public class ConversionService {

    private static final BigDecimal ONE_THOUSAND = new BigDecimal("1000");
    private static final BigDecimal TEN_THOUSAND = new BigDecimal("10000");
    private static final BigDecimal LOW_TIER_RATE = new BigDecimal("0.0100");
    private static final BigDecimal MID_TIER_RATE = new BigDecimal("0.0050");
    private static final BigDecimal HIGH_TIER_RATE = new BigDecimal("0.0025");
    private static final BigDecimal MIN_FEE = new BigDecimal("1.00");

    private final RateRepository rates;

    public ConversionService(RateRepository rates) {
        this.rates = rates;
    }

    public ConversionResult convert(String base, String quote, BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("amount must be greater than 0");
        }

        String normalizedBase = base.toUpperCase(Locale.ROOT);
        String normalizedQuote = quote.toUpperCase(Locale.ROOT);
        RateView rate = rates.findLatestRate(normalizedBase, normalizedQuote)
                .orElseThrow(() -> new RateNotFoundException(normalizedBase, normalizedQuote));

        BigDecimal normalizedAmount = amount.setScale(2, RoundingMode.HALF_UP);
        BigDecimal converted = normalizedAmount.multiply(rate.rate()).setScale(2, RoundingMode.HALF_UP);
        BigDecimal fee = calculateFee(normalizedAmount);
        BigDecimal total = normalizedAmount.add(fee).setScale(2, RoundingMode.HALF_UP);

        return new ConversionResult(
                normalizedBase,
                normalizedQuote,
                normalizedAmount,
                rate.rate(),
                converted,
                fee,
                total);
    }

    public BigDecimal calculateFee(BigDecimal amount) {
        BigDecimal normalizedAmount = amount.setScale(2, RoundingMode.HALF_UP);
        BigDecimal rate = LOW_TIER_RATE;

        if (normalizedAmount.compareTo(TEN_THOUSAND) >= 0) {
            rate = HIGH_TIER_RATE;
        } else if (normalizedAmount.compareTo(ONE_THOUSAND) >= 0) {
            rate = MID_TIER_RATE;
        }

        BigDecimal fee = normalizedAmount.multiply(rate).setScale(2, RoundingMode.HALF_UP);
        return fee.max(MIN_FEE);
    }
}