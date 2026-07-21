package com.fx.transfers;

import java.math.BigDecimal;

public record TransferRequest(String base, String quote, BigDecimal amount) {
}