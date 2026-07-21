package com.fx.transfers;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TransferController.class)
class TransferControllerTest {

    @Autowired
    MockMvc mvc;

    @MockBean
    TransferRepository repo;

    @Test
    void returnsTransfersNewestFirst() throws Exception {
        when(repo.findAll()).thenReturn(List.of(
                new TransferView(203, 1, 4, new BigDecimal("50.00"), "EUR", LocalDateTime.parse("2026-01-12T16:10:00"), "COMPLETED"),
                new TransferView(202, 1, 4, new BigDecimal("25.00"), "EUR", LocalDateTime.parse("2026-01-12T16:09:00"), "COMPLETED")));

        mvc.perform(get("/api/transfers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(203))
                .andExpect(jsonPath("$[0].amount").value(50.00))
                .andExpect(jsonPath("$[1].id").value(202));
    }

    @Test
    void recordsATransfer() throws Exception {
        when(repo.add(any(TransferRequest.class))).thenReturn(1);

        mvc.perform(post("/api/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"base\":\"eur\",\"quote\":\"usd\",\"amount\":100.00}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.base").value("EUR"))
                .andExpect(jsonPath("$.quote").value("USD"))
                .andExpect(jsonPath("$.amount").value(100.00));

        verify(repo).add(any(TransferRequest.class));
    }

    @Test
    void rejectsMissingFieldsWith400() throws Exception {
        mvc.perform(post("/api/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"base\":\"EUR\",\"quote\":\"USD\",\"amount\":0}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("base, quote and amount > 0 are required"));
    }

    @Test
    void rejectsMalformedJsonWithJsonError() throws Exception {
        mvc.perform(post("/api/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"base\":\"EUR\","))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("request body is invalid"))
                .andExpect(jsonPath("$.trace").doesNotExist());
    }
}