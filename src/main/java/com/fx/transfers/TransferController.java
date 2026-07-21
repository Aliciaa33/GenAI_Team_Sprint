package com.fx.transfers;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/** Records completed conversions and exposes their newest-first history. */
@RestController
public class TransferController {

    private final TransferRepository repository;

    public TransferController(TransferRepository repository) {
        this.repository = repository;
    }

    @PostMapping("/api/transfers")
    @ResponseStatus(HttpStatus.CREATED)
    public Transfer add(@RequestBody TransferRequest request) {
        validate(request);
        Transfer transfer = new Transfer(null, request.fromAccount(), request.toAccount(), request.amount(),
                request.currencyCode().trim().toUpperCase(), LocalDateTime.now(), "COMPLETED");
        repository.add(transfer);
        return transfer;
    }

    @GetMapping("/api/transfers")
    public List<Transfer> all() {
        return repository.findAllNewestFirst();
    }

    private void validate(TransferRequest request) {
        if (request == null || request.fromAccount() == null || request.toAccount() == null
                || request.amount() == null || request.amount().compareTo(BigDecimal.ZERO) <= 0
                || request.currencyCode() == null || request.currencyCode().isBlank()) {
            throw new IllegalArgumentException("fromAccount, toAccount, positive amount and currencyCode are required");
        }
    }
}
