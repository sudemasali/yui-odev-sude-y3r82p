package com.finflow.transaction;

import com.finflow.transaction.dto.PageResponse;
import com.finflow.transaction.dto.TransactionResponse;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.Instant;

@RestController
@RequestMapping("/api/accounts/{accountId}/transactions")
public class AccountTransactionController {

    private final TransactionService transactionService;

    public AccountTransactionController(
            TransactionService transactionService) {

        this.transactionService = transactionService;
    }

    @GetMapping
    public PageResponse<TransactionResponse> getAccountTransactions(
            @PathVariable Long accountId,

            @RequestParam(required = false)
            TransactionType type,

            @RequestParam(required = false)
            TransactionStatus status,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            Instant startDate,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            Instant endDate,

            @RequestParam(required = false)
            BigDecimal minAmount,

            @RequestParam(required = false)
            BigDecimal maxAmount,

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "10")
            int size,

            @RequestParam(defaultValue = "createdAt")
            String sortBy,

            @RequestParam(defaultValue = "DESC")
            String sortDirection) {

        return transactionService.getAccountTransactions(
                accountId,
                type,
                status,
                startDate,
                endDate,
                minAmount,
                maxAmount,
                page,
                size,
                sortBy,
                sortDirection
        );
    }
}