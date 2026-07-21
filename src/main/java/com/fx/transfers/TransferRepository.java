package com.fx.transfers;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class TransferRepository {

    private final JdbcTemplate jdbc;

    private static final RowMapper<Transfer> MAPPER = (rs, rowNum) -> new Transfer(
            rs.getInt("id"),
            rs.getInt("from_account"),
            rs.getInt("to_account"),
            rs.getBigDecimal("amount"),
            rs.getString("currency_code"),
            rs.getTimestamp("executed_at").toLocalDateTime(),
            rs.getString("status"));

    public TransferRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public int add(Transfer transfer) {
        return jdbc.update("""
                INSERT INTO transfer (from_account, to_account, amount, currency_code, executed_at, status)
                VALUES (?, ?, ?, ?, ?, ?)
                """, transfer.fromAccount(), transfer.toAccount(), transfer.amount(), transfer.currencyCode(),
                transfer.executedAt(), transfer.status());
    }

    public List<Transfer> findAllNewestFirst() {
        return jdbc.query("""
                SELECT id, from_account, to_account, amount, currency_code, executed_at, status
                FROM transfer
                ORDER BY executed_at DESC, id DESC
                """, MAPPER);
    }
}
