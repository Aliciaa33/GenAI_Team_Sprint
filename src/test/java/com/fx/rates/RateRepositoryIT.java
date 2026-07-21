package com.fx.rates;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.MountableFile;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * DB INTEGRATION TEST (`*IT` -> runs on `./mvnw verify`, needs Docker; skipped without it —
 * see com.fx.sample.CurrencyRepositoryIT for the pattern). Boots a real MySQL, runs the real
 * seed, and exercises the actual "latest per pair" SQL.
 */
@SpringBootTest
@Testcontainers(disabledWithoutDocker = true)
class RateRepositoryIT {

    @Container
    static final MySQLContainer<?> mysql = new MySQLContainer<>("mysql:8")
            .withDatabaseName("fxdb")
            .withCopyFileToContainer(
                    MountableFile.forHostPath("ops/fxdb-seed.sql"),
                    "/docker-entrypoint-initdb.d/01-seed.sql");

    @DynamicPropertySource
    static void datasource(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", mysql::getJdbcUrl);
        registry.add("spring.datasource.username", mysql::getUsername);
        registry.add("spring.datasource.password", mysql::getPassword);
    }

    @Autowired
    RateRepository repo;

    @Test
    void returnsExactlyOneRowPerPair() {
        // seed has 10 distinct (base, quote) pairs across 3 rate_dates each
        assertThat(repo.findLatest()).hasSize(10);
    }

    @Test
    void eurUsdIsTheCheckpointRate() {
        var eurUsd = repo.findLatest().stream()
                .filter(r -> r.base().equals("EUR") && r.quote().equals("USD"))
                .findFirst()
                .orElseThrow();

        assertThat(eurUsd.rate()).isEqualByComparingTo(new BigDecimal("1.0818"));
        assertThat(eurUsd.rateDate()).isEqualTo(LocalDate.of(2026, 1, 12));
    }

    @Test
    void findsTheLatestRateForOnePair() {
        var eurUsd = repo.findLatest("EUR", "USD").orElseThrow();

        assertThat(eurUsd.rate()).isEqualByComparingTo(new BigDecimal("1.0818"));
        assertThat(eurUsd.rateDate()).isEqualTo(LocalDate.of(2026, 1, 12));
    }
}
