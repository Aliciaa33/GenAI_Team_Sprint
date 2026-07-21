package com.fx.convert;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

/** GET /api/convert?base=EUR&quote=USD&amount=100 */
@RestController
public class ConversionController {

    private final ConversionService service;

    public ConversionController(ConversionService service) {
        this.service = service;
    }

    @GetMapping("/api/convert")
    public Conversion convert(
            @RequestParam String base,
            @RequestParam String quote,
            @RequestParam BigDecimal amount) {
        return service.convert(base, quote, amount);
    }
}
