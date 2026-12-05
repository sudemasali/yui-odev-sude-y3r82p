package com.finflow.account.dto;

import com.finflow.account.AccountStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record AccountResponse(
    Long id,
    Long customerId,
    String accountNumber,
    BigDecimal balance,
    AccountStatus status,
    Instant createdAt,
    Instant updatedAt
) {
}