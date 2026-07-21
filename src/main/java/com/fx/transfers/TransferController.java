package com.fx.transfers;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Locale;

@RestController
public class TransferController {

    private final TransferRepository repo;

    public TransferController(TransferRepository repo) {
        this.repo = repo;
    }

    @GetMapping("/api/transfers")
    public List<TransferView> all() {
        return repo.findAll();
    }

    @PostMapping("/api/transfers")
    @ResponseStatus(HttpStatus.CREATED)
    public TransferRequest add(@RequestBody TransferRequest transfer) {
        validate(transfer);
        TransferRequest normalized = new TransferRequest(
                transfer.base().toUpperCase(Locale.ROOT),
                transfer.quote().toUpperCase(Locale.ROOT),
                transfer.amount());
        repo.add(normalized);
        return normalized;
    }

    private void validate(TransferRequest transfer) {
        if (transfer == null
                || transfer.base() == null || transfer.base().isBlank()
                || transfer.quote() == null || transfer.quote().isBlank()
                || transfer.amount() == null || transfer.amount().signum() <= 0) {
            throw new IllegalArgumentException("base, quote and amount > 0 are required");
        }
    }
}