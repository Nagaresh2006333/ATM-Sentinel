package com.atmsentinel.controller;

import com.atmsentinel.dto.request.TransactionRequest;
import com.atmsentinel.dto.request.TransferRequest;
import com.atmsentinel.security.TokenService;
import com.atmsentinel.service.TransactionService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    private long customerId(HttpServletRequest request) {
        return ((TokenService.Principal) request.getAttribute("principal")).id();
    }

    @PostMapping("/withdraw")
    public Object withdraw(
            @Valid @RequestBody TransactionRequest request,
            HttpServletRequest httpRequest
    ) {
        return transactionService.withdraw(
                customerId(httpRequest),
                request.atmId(),
                request.amount(),
                request.idempotencyKey()
        );
    }

    @PostMapping("/deposit")
    public Object deposit(
            @Valid @RequestBody TransactionRequest request,
            HttpServletRequest httpRequest
    ) {
        return transactionService.deposit(
                customerId(httpRequest),
                request.atmId(),
                request.amount(),
                request.idempotencyKey()
        );
    }

    @PostMapping("/transfer")
    public Object transfer(
            @Valid @RequestBody TransferRequest request,
            HttpServletRequest httpRequest
    ) {
        return transactionService.transfer(
                customerId(httpRequest),
                request.destinationAccountNumber(),
                request.amount(),
                request.idempotencyKey()
        );
    }

    @GetMapping("/history")
    public Object history(HttpServletRequest httpRequest) {
        return transactionService.history(customerId(httpRequest));
    }
}
