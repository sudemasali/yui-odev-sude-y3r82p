package com.finflow.transaction.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record TransferRequest(

    @NotNull(message = "Source account ID is required")
    @Positive(message = "Source account ID must be positive")
    Long sourceAccountId,

    @NotNull(message = "Target account ID is required")
    @Positive(message = "Target account ID must be positive")
    Long targetAccountId,

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01",
            message = "Amount must be at least 0.01")
    @Digits(integer = 17, fraction = 2,
            message = "Invalid amount precision")
    BigDecimal amount

) {
}