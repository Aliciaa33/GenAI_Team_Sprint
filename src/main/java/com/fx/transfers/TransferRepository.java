package com.fx.transfers;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public class TransferRepository {

    private static final RowMapper<TransferView> MAPPER = (rs, rowNum) -> new TransferView(
            rs.getLong("id"),
            rs.getLong("from_account"),
            rs.getLong("to_account"),
            rs.getBigDecimal("amount"),
            rs.getString("currency_code"),
            rs.getTimestamp("executed_at").toLocalDateTime(),
            rs.getString("status"));

    private final JdbcTemplate jdbc;

    public TransferRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<TransferView> findAll() {
        return jdbc.query("""
                SELECT id, from_account, to_account, amount, currency_code, executed_at, status
                FROM transfer
                ORDER BY executed_at DESC, id DESC
                """, MAPPER);
    }

    public int add(TransferRequest transfer) {
        Long fromAccount = findRepresentativeAccountId(transfer.base());
        Long toAccount = findRepresentativeAccountId(transfer.quote());
        LocalDateTime executedAt = LocalDateTime.now().withNano(0);

        return jdbc.update("""
                INSERT INTO transfer (from_account, to_account, amount, currency_code, executed_at, status)
                VALUES (?, ?, ?, ?, ?, ?)
                """,
                fromAccount,
                toAccount,
                transfer.amount(),
                transfer.base(),
                Timestamp.valueOf(executedAt),
                "COMPLETED");
    }

    private Long findRepresentativeAccountId(String currencyCode) {
        Long preferred = jdbc.query("""
                SELECT id
                FROM account
                WHERE currency_code = ?
                ORDER BY id
                LIMIT 1
                """, rs -> rs.next() ? rs.getLong("id") : null, currencyCode);
        if (preferred != null) {
            return preferred;
        }

        Long fallback = jdbc.query("SELECT id FROM account ORDER BY id LIMIT 1",
                rs -> rs.next() ? rs.getLong("id") : null);
        if (fallback == null) {
            throw new IllegalStateException("no accounts available to record a transfer");
        }
        return fallback;
    }
}