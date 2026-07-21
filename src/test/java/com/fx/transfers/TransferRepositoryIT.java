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
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Testcontainers(disabledWithoutDocker = true)
class TransferRepositoryIT {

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
    TransferRepository repo;

    @Test
    void insertsANewTransferRow() {
        int before = repo.findAll().size();

        repo.add(new TransferRequest("EUR", "USD", new BigDecimal("100.00")));

        assertThat(repo.findAll()).hasSize(before + 1);
    }

    @Test
    void returnsTransfersNewestFirst() {
        repo.add(new TransferRequest("EUR", "USD", new BigDecimal("100.00")));
        repo.add(new TransferRequest("EUR", "USD", new BigDecimal("200.00")));

        List<TransferView> transfers = repo.findAll();
        assertThat(transfers.get(0).amount()).isEqualByComparingTo("200.00");
        assertThat(transfers.get(1).amount()).isEqualByComparingTo("100.00");
    }
}