package com.fx.history;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class RateHistoryRepository {

    private final JdbcTemplate jdbc;

    private static final RowMapper<RateHistory> MAPPER = (rs, rowNum) -> new RateHistory(
            rs.getBigDecimal("rate"), rs.getDate("rate_date").toLocalDate());

    public RateHistoryRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<RateHistory> findByPair(String base, String quote) {
        return jdbc.query("""
                SELECT rate, rate_date
                FROM fx_rate
                WHERE base_code = ? AND quote_code = ?
                ORDER BY rate_date
                """, MAPPER, base, quote);
    }
}
