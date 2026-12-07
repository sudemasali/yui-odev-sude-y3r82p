package com.finflow.transaction;

import com.finflow.transaction.dto.DepositRequest;
import com.finflow.transaction.dto.WithdrawalRequest;
import com.finflow.transaction.dto.TransferRequest;
import com.finflow.transaction.dto.TransactionResponse;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(
            TransactionService transactionService) {

        this.transactionService = transactionService;
    }

    @PostMapping("/deposit")
    public ResponseEntity<TransactionResponse> deposit(
            @Valid @RequestBody DepositRequest request) {

        return buildResponse(
                transactionService.deposit(request));
    }

    @PostMapping("/withdraw")
    public ResponseEntity<TransactionResponse> withdraw(
            @Valid @RequestBody WithdrawalRequest request) {

        return buildResponse(
                transactionService.withdraw(request));
    }

    @PostMapping("/transfer")
    public ResponseEntity<TransactionResponse> transfer(
            @Valid @RequestBody TransferRequest request) {

        return buildResponse(
                transactionService.transfer(request));
    }

    @GetMapping("/{transactionNumber}")
    public TransactionResponse getTransaction(
            @PathVariable UUID transactionNumber) {

        return transactionService.getTransaction(
                transactionNumber);
    }

    private ResponseEntity<TransactionResponse> buildResponse(
            TransactionResponse response) {

        if (response.status() == TransactionStatus.FAILED) {

            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body(response);
        }

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
}