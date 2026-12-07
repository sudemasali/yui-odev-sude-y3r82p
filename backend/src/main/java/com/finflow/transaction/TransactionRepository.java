package com.finflow.transaction;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TransactionRepository
        extends JpaRepository<Transaction, Long>,
                JpaSpecificationExecutor<Transaction> {

    Optional<Transaction> findByTransactionNumber(
            UUID transactionNumber);

    interface TransactionAggregate {

        TransactionType getType();

        TransactionStatus getStatus();

        Long getTransactionCount();

        BigDecimal getTotalAmount();
    }

    @Query("""
            SELECT t.type AS type,
                   t.status AS status,
                   COUNT(t) AS transactionCount,
                   SUM(t.amount) AS totalAmount
            FROM Transaction t
            GROUP BY t.type, t.status
            """)
    List<TransactionAggregate> summarizeAll();

    @Query("""
            SELECT t.type AS type,
                   t.status AS status,
                   COUNT(t) AS transactionCount,
                   SUM(t.amount) AS totalAmount
            FROM Transaction t
            WHERE t.createdAt >= :startDate
              AND t.createdAt < :endDate
            GROUP BY t.type, t.status
            """)
    List<TransactionAggregate> summarizeBetween(
            @Param("startDate") Instant startDate,
            @Param("endDate") Instant endDate);

    @Query("""
            SELECT t.type AS type,
                   t.status AS status,
                   COUNT(t) AS transactionCount,
                   SUM(t.amount) AS totalAmount
            FROM Transaction t
            WHERE t.targetAccount.id = :accountId
            GROUP BY t.type, t.status
            """)
    List<TransactionAggregate> summarizeIncoming(
            @Param("accountId") Long accountId);

    @Query("""
            SELECT t.type AS type,
                   t.status AS status,
                   COUNT(t) AS transactionCount,
                   SUM(t.amount) AS totalAmount
            FROM Transaction t
            WHERE t.sourceAccount.id = :accountId
            GROUP BY t.type, t.status
            """)
    List<TransactionAggregate> summarizeOutgoing(
            @Param("accountId") Long accountId);
}