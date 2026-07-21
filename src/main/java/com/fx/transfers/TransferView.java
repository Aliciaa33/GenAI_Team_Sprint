package com.fx.transfers;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransferView(
        long id,
        long fromAccount,
        long toAccount,
        BigDecimal amount,
        String currencyCode,
        LocalDateTime executedAt,
        String status) {
}