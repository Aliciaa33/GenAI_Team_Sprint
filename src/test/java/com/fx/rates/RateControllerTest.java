package com.fx.rates;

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

@WebMvcTest(RateController.class)
class RateControllerTest {

    @Autowired
    MockMvc mvc;

    @MockBean
    RateRepository repo;

    @Test
    void returnsLatestRatesAsJson() throws Exception {
        when(repo.findLatestRates()).thenReturn(List.of(
                new RateView("EUR", "USD", new BigDecimal("1.0818"), LocalDate.parse("2026-01-12")),
                new RateView("USD", "JPY", new BigDecimal("147.6026"), LocalDate.parse("2026-01-12"))));

        mvc.perform(get("/api/rates"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].base").value("EUR"))
                .andExpect(jsonPath("$[0].quote").value("USD"))
                .andExpect(jsonPath("$[0].rate").value(1.0818))
                .andExpect(jsonPath("$[0].rateDate").value("2026-01-12"));
    }

    @Test
    void returnsEmptyArrayWhenNoRatesExist() throws Exception {
        when(repo.findLatestRates()).thenReturn(List.of());

        mvc.perform(get("/api/rates"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void returnsSinglePairRate() throws Exception {
        when(repo.findLatestRate("EUR", "USD")).thenReturn(java.util.Optional.of(
                new RateView("EUR", "USD", new BigDecimal("1.0818"), LocalDate.parse("2026-01-12"))));

        mvc.perform(get("/api/rates/EUR/USD"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.base").value("EUR"))
                .andExpect(jsonPath("$.quote").value("USD"))
                .andExpect(jsonPath("$.rate").value(1.0818))
                .andExpect(jsonPath("$.rateDate").value("2026-01-12"));
    }

    @Test
    void returns404ForUnknownPair() throws Exception {
        when(repo.findLatestRate("EUR", "XXX")).thenReturn(java.util.Optional.empty());

        mvc.perform(get("/api/rates/EUR/XXX"))
                .andExpect(status().isNotFound())
                                .andExpect(jsonPath("$.error").value("Unknown rate pair: EUR/XXX"))
                                .andExpect(jsonPath("$.trace").doesNotExist());
    }
}