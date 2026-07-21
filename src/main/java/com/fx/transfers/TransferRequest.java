package com.fx.transfers;

import java.math.BigDecimal;

/** The customer-supplied fields needed to record a completed conversion. */
public record TransferRequest(
        Integer fromAccount,
        Integer toAccount,
        BigDecimal amount,
        String currencyCode) {
}
