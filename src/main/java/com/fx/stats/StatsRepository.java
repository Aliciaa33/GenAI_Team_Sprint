package com.fx.stats;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Date;

@Repository
public class StatsRepository {

    private final JdbcTemplate jdbc;

    public StatsRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public MarketStats marketStats() {
        long totalTransfers = jdbc.queryForObject("SELECT COUNT(*) FROM transfer", Long.class);
        String busiestCurrency = jdbc.queryForObject("""
                SELECT currency_code
                FROM transfer
                GROUP BY currency_code
                ORDER BY COUNT(*) DESC, currency_code
                LIMIT 1
                """, String.class);
        Date latestRateDate = jdbc.queryForObject("SELECT MAX(rate_date) FROM fx_rate", Date.class);
        return new MarketStats(totalTransfers, busiestCurrency, latestRateDate.toLocalDate());
    }
}
