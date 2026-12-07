package com.finflow.transaction.dto;

import com.finflow.transaction.TransactionType;
import com.finflow.transaction.TransactionStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record TransactionResponse(
    Long id,
    UUID transactionNumber,
    Long sourceAccountId,
    Long targetAccountId,
    BigDecimal amount,
    TransactionType type,
    TransactionStatus status,
    String failureReason,
    Instant createdAt,
    Instant completedAt
) {
}