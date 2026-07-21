package com.fx.rates;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * GET /api/rates -> 200 + JSON array, one row per pair (the latest rate_date), e.g.
 * [{ "base":"EUR","quote":"USD","rate":1.0818,"rateDate":"2026-01-12" }, ...]
 * Read-only — no write path (out of scope for this feature).
 */
@RestController
public class RateController {

    private final RateRepository repo;

    public RateController(RateRepository repo) {
        this.repo = repo;
    }

    @GetMapping("/api/rates")
    public List<Rate> all() {
        return repo.findLatest();
    }

    @GetMapping("/api/rates/{base}/{quote}")
    public Rate one(@PathVariable String base, @PathVariable String quote) {
        return repo.findLatest(base, quote)
                .orElseThrow(() -> new RateNotFoundException(base, quote));
    }
}
