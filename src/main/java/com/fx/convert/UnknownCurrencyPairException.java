package com.fx.convert;

/** Raised when no latest exchange rate exists for a requested currency pair. */
public class UnknownCurrencyPairException extends RuntimeException {

    public UnknownCurrencyPairException(String base, String quote) {
        super("rate not found for " + base + "/" + quote);
    }
}
