package com.finflow.transaction.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record WithdrawalRequest(

    @NotNull(message = "Account ID is required")
    @Positive(message = "Account ID must be positive")
    Long accountId,

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01",
            message = "Amount must be at least 0.01")
    @Digits(integer = 17, fraction = 2,
            message = "Invalid amount precision")
    BigDecimal amount

) {
}