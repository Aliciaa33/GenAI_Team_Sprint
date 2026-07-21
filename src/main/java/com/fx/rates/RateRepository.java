package com.fx.rates;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class RateRepository {

    private static final RowMapper<RateView> MAPPER = (rs, rowNum) -> new RateView(
            rs.getString("base"),
            rs.getString("quote"),
            rs.getBigDecimal("rate"),
            rs.getDate("rate_date").toLocalDate());

    private final JdbcTemplate jdbc;

    public RateRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<RateView> findLatestRates() {
        return jdbc.query("""
                SELECT r.base_code AS base,
                       r.quote_code AS quote,
                       r.rate,
                       r.rate_date
                FROM fx_rate r
                JOIN (
                    SELECT base_code, quote_code, MAX(rate_date) AS max_rate_date
                    FROM fx_rate
                    GROUP BY base_code, quote_code
                ) latest
                  ON latest.base_code = r.base_code
                 AND latest.quote_code = r.quote_code
                 AND latest.max_rate_date = r.rate_date
                ORDER BY r.base_code, r.quote_code
                """, MAPPER);
    }

        public Optional<RateView> findLatestRate(String base, String quote) {
                List<RateView> matches = jdbc.query("""
                                SELECT base_code AS base,
                                             quote_code AS quote,
                                             rate,
                                             rate_date
                                FROM fx_rate
                                WHERE base_code = ?
                                    AND quote_code = ?
                                ORDER BY rate_date DESC
                                LIMIT 1
                                """, MAPPER, base, quote);
                return matches.stream().findFirst();
        }
}