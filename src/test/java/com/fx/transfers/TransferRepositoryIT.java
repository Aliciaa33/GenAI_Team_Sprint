package com.fx.transfers;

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
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Testcontainers(disabledWithoutDocker = true)
class TransferRepositoryIT {

    @Container
    static final MySQLContainer<?> mysql = new MySQLContainer<>("mysql:8")
            .withDatabaseName("fxdb")
            .withCopyFileToContainer(MountableFile.forHostPath("ops/fxdb-seed.sql"),
                    "/docker-entrypoint-initdb.d/01-seed.sql");

    @DynamicPropertySource
    static void datasource(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", mysql::getJdbcUrl);
        registry.add("spring.datasource.username", mysql::getUsername);
        registry.add("spring.datasource.password", mysql::getPassword);
    }

    @Autowired
    TransferRepository repository;

    @Test
    void insertsAndReturnsTheNewestTransferFirst() {
        int before = repository.findAllNewestFirst().size();
        repository.add(new Transfer(null, 1, 4, new BigDecimal("100.00"), "EUR",
                LocalDateTime.of(2026, 1, 13, 10, 0), "COMPLETED"));

        var transfers = repository.findAllNewestFirst();

        assertThat(transfers).hasSize(before + 1);
        assertThat(transfers.getFirst().amount()).isEqualByComparingTo("100.00");
        assertThat(transfers.getFirst().currencyCode()).isEqualTo("EUR");
    }
}
