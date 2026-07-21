package com.fx.rates;

public class RateNotFoundException extends RuntimeException {

    public RateNotFoundException(String base, String quote) {
        super("Unknown rate pair: " + base + "/" + quote);
    }
}