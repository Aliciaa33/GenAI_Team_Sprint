package com.fx.history;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class RateHistoryController {

    private final RateHistoryRepository repository;

    public RateHistoryController(RateHistoryRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/api/rates/{base}/{quote}/history")
    public List<RateHistory> history(@PathVariable String base, @PathVariable String quote) {
        return repository.findByPair(base, quote);
    }
}
