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
    TransferRepository repository;

    @Test
    void recordsAConversion() throws Exception {
        when(repository.add(any(Transfer.class))).thenReturn(1);

        mvc.perform(post("/api/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fromAccount\":1,\"toAccount\":4,\"amount\":100,\"currencyCode\":\"EUR\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.fromAccount").value(1))
                .andExpect(jsonPath("$.toAccount").value(4))
                .andExpect(jsonPath("$.amount").value(100))
                .andExpect(jsonPath("$.currencyCode").value("EUR"))
                .andExpect(jsonPath("$.status").value("COMPLETED"));

        verify(repository).add(any(Transfer.class));
    }

    @Test
    void returnsTransfersNewestFirst() throws Exception {
        when(repository.findAllNewestFirst()).thenReturn(List.of(
                new Transfer(201, 1, 4, new BigDecimal("100.00"), "EUR",
                        LocalDateTime.of(2026, 1, 13, 10, 0), "COMPLETED"),
                new Transfer(200, 4, 1, new BigDecimal("90.00"), "USD",
                        LocalDateTime.of(2026, 1, 12, 10, 0), "COMPLETED")));

        mvc.perform(get("/api/transfers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(201))
                .andExpect(jsonPath("$[1].id").value(200));
    }

    @Test
    void rejectsAnInvalidTransferWithCleanJsonError() throws Exception {
        mvc.perform(post("/api/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fromAccount\":1,\"toAccount\":4,\"amount\":0,\"currencyCode\":\"EUR\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }
}
