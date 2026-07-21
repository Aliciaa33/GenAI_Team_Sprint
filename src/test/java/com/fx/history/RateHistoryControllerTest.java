package com.fx.history;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RateHistoryController.class)
class RateHistoryControllerTest {

    @Autowired
    MockMvc mvc;

    @MockBean
    RateHistoryRepository repository;

    @Test
    void returnsEurUsdOldestToNewest() throws Exception {
        when(repository.findByPair("EUR", "USD")).thenReturn(List.of(
                new RateHistory(new BigDecimal("1.0812"), LocalDate.of(2026, 1, 10)),
                new RateHistory(new BigDecimal("1.0881"), LocalDate.of(2026, 1, 11)),
                new RateHistory(new BigDecimal("1.0818"), LocalDate.of(2026, 1, 12))));

        mvc.perform(get("/api/rates/EUR/USD/history"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].rateDate").value("2026-01-10"))
                .andExpect(jsonPath("$[2].rate").value(1.0818))
                .andExpect(jsonPath("$[2].rateDate").value("2026-01-12"));
    }

    @Test
    void unknownPairReturnsAnEmptyArray() throws Exception {
        when(repository.findByPair("EUR", "XXX")).thenReturn(List.of());

        mvc.perform(get("/api/rates/EUR/XXX/history"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());
    }
}
