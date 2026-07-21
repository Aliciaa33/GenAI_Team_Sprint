package com.fx.convert;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

@RestController
public class ConvertController {

    private final ConversionService service;

    public ConvertController(ConversionService service) {
        this.service = service;
    }

    @GetMapping("/api/convert")
    public ConversionResult convert(
            @RequestParam String base,
            @RequestParam String quote,
            @RequestParam BigDecimal amount) {
        return service.convert(base, quote, amount);
    }
}