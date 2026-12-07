package com.finflow.transaction;

import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.Instant;

public final class TransactionSpecification {

    private TransactionSpecification() {
    }

    public static Specification<Transaction> belongsToAccount(
            Long accountId) {

        return (root, query, cb) -> cb.or(
                cb.equal(root.get("sourceAccount").get("id"), accountId),
                cb.equal(root.get("targetAccount").get("id"), accountId)
        );
    }

    public static Specification<Transaction> hasType(
            TransactionType type) {

        return (root, query, cb) -> type == null
                ? cb.conjunction()
                : cb.equal(root.get("type"), type);
    }

    public static Specification<Transaction> hasStatus(
            TransactionStatus status) {

        return (root, query, cb) -> status == null
                ? cb.conjunction()
                : cb.equal(root.get("status"), status);
    }

    public static Specification<Transaction> createdAfter(
            Instant startDate) {

        return (root, query, cb) -> startDate == null
                ? cb.conjunction()
                : cb.greaterThanOrEqualTo(
                        root.<Instant>get("createdAt"), startDate);
    }

    public static Specification<Transaction> createdBefore(
            Instant endDate) {

        return (root, query, cb) -> endDate == null
                ? cb.conjunction()
                : cb.lessThanOrEqualTo(
                        root.<Instant>get("createdAt"), endDate);
    }

    public static Specification<Transaction> minimumAmount(
            BigDecimal minAmount) {

        return (root, query, cb) -> minAmount == null
                ? cb.conjunction()
                : cb.greaterThanOrEqualTo(
                        root.<BigDecimal>get("amount"), minAmount);
    }

    public static Specification<Transaction> maximumAmount(
            BigDecimal maxAmount) {

        return (root, query, cb) -> maxAmount == null
                ? cb.conjunction()
                : cb.lessThanOrEqualTo(
                        root.<BigDecimal>get("amount"), maxAmount);
    }
}