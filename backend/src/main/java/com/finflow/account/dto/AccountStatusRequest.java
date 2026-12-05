package com.finflow.account.dto;

import com.finflow.account.AccountStatus;
import jakarta.validation.constraints.NotNull;

public record AccountStatusRequest(

    @NotNull(message = "Account status is required")
    AccountStatus status

) {
}