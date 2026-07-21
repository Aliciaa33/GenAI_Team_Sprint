package com.fx.rates;

/** Raised when the requested currency pair has no stored rate. */
public class RateNotFoundException extends RuntimeException {

    public RateNotFoundException(String base, String quote) {
        super("rate not found for " + base + "/" + quote);
    }
}
