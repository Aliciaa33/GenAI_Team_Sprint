package com.fx.transfers;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** One recorded currency transfer. */
public record Transfer(
        Integer id,
        int fromAccount,
        int toAccount,
        BigDecimal amount,
        String currencyCode,
        LocalDateTime executedAt,
        String status) {
}
