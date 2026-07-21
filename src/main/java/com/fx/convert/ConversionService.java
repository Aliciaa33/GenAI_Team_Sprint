package com.fx.convert;

import com.fx.rates.Rate;
import com.fx.rates.RateRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class ConversionService {

    private final RateRepository rates;
    private final FeeCalculator fees = new FeeCalculator();

    public ConversionService(RateRepository rates) {
        this.rates = rates;
    }

    public Conversion convert(String base, String quote, BigDecimal amount) {
        if (amount.signum() <= 0) {
            throw new IllegalArgumentException("amount must be greater than zero");
        }

        Rate rate = rates.findLatest().stream()
                .filter(candidate -> candidate.base().equals(base) && candidate.quote().equals(quote))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("rate not found for " + base + "/" + quote));
        BigDecimal fee = fees.calculate(amount);
        BigDecimal converted = amount.multiply(rate.rate()).setScale(2, RoundingMode.HALF_UP);
        BigDecimal total = amount.add(fee).setScale(2, RoundingMode.HALF_UP);

        return new Conversion(amount, rate.rate(), converted, fee, total);
    }
}
