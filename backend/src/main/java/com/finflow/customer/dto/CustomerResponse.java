package com.finflow.customer.dto;

import java.time.Instant;

public record CustomerResponse(
    Long id,
    String firstName,
    String lastName,
    String email,
    Instant createdAt,
    Instant updatedAt
) {
}