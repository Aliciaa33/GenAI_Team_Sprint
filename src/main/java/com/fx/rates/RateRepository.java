package com.fx.rates;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Data access for `fx_rate` (history table — many rows per pair, one per rate_date).
 * "Latest per pair" = the row whose rate_date is the max rate_date for that (base, quote).
 */
@Repository
public class RateRepository {

    private final JdbcTemplate jdbc;

    private static final RowMapper<Rate> MAPPER = (rs, rowNum) -> new Rate(
            rs.getString("base_code"),
            rs.getString("quote_code"),
            rs.getBigDecimal("rate"),
            rs.getDate("rate_date").toLocalDate());

    public RateRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Rate> findLatest() {
        return jdbc.query("""
                SELECT r.base_code, r.quote_code, r.rate, r.rate_date
                FROM fx_rate r
                INNER JOIN (
                    SELECT base_code, quote_code, MAX(rate_date) AS max_date
                    FROM fx_rate
                    GROUP BY base_code, quote_code
                ) latest
                  ON r.base_code = latest.base_code
                 AND r.quote_code = latest.quote_code
                 AND r.rate_date = latest.max_date
                ORDER BY r.base_code, r.quote_code
                """, MAPPER);
    }

    /** Returns the latest stored rate for one base/quote pair. */
    public Optional<Rate> findLatest(String base, String quote) {
        return jdbc.query("""
                SELECT r.base_code, r.quote_code, r.rate, r.rate_date
                FROM fx_rate r
                WHERE r.base_code = ?
                  AND r.quote_code = ?
                  AND r.rate_date = (
                      SELECT MAX(rate_date)
                      FROM fx_rate
                      WHERE base_code = ? AND quote_code = ?
                  )
                """, MAPPER, base, quote, base, quote).stream().findFirst();
    }
}
