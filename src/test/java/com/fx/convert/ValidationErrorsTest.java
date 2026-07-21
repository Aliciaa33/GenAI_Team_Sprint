package com.fx.convert;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ConversionController.class)
class ValidationErrorsTest {

    @Autowired
    MockMvc mvc;

    @MockBean
    ConversionService service;

    @Test
    void missingAmountReturnsClean400Json() throws Exception {
        mvc.perform(get("/api/convert?base=EUR&quote=USD"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("parameter 'amount' is required"))
                .andExpect(jsonPath("$.trace").doesNotExist());
    }

    @Test
    void nonNumericAmountReturnsClean400Json() throws Exception {
        mvc.perform(get("/api/convert?base=EUR&quote=USD&amount=abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("parameter 'amount' must be a valid number"))
                .andExpect(jsonPath("$.trace").doesNotExist());
    }

    @Test
    void unknownPairReturnsClean404Json() throws Exception {
        when(service.convert("EUR", "XXX", new BigDecimal("100")))
                .thenThrow(new UnknownCurrencyPairException("EUR", "XXX"));

        mvc.perform(get("/api/convert?base=EUR&quote=XXX&amount=100"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("rate not found for EUR/XXX"))
                .andExpect(jsonPath("$.trace").doesNotExist());
    }
}
