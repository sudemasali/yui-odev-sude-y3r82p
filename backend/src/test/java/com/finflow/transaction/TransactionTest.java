package com.finflow.transaction;

import com.finflow.account.Account;
import com.finflow.customer.Customer;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class TransactionTest {

    private Transaction transaction;

    @BeforeEach
    void setUp() {

        Customer customer = new Customer(
                "Test", "Customer", "test@example.com"
        );

        Account account = new Account(
                customer, "FF-TEST-001"
        );

        transaction = new Transaction(
                null,
                account,
                new BigDecimal("100.00"),
                TransactionType.DEPOSIT
        );
    }

    @Test
    void newTransactionShouldBePending() {

        assertEquals(
                TransactionStatus.PENDING,
                transaction.getStatus()
        );

        assertNotNull(transaction.getTransactionNumber());
        assertNotNull(transaction.getCreatedAt());
        assertNull(transaction.getCompletedAt());
        assertNull(transaction.getFailureReason());
    }

    @Test
    void transactionShouldBecomeSuccessful() {

        transaction.markSuccess();

        assertEquals(
                TransactionStatus.SUCCESS,
                transaction.getStatus()
        );

        assertNotNull(transaction.getCompletedAt());
        assertNull(transaction.getFailureReason());
    }

    @Test
    void transactionShouldBecomeFailed() {

        transaction.markFailed("Insufficient balance");

        assertEquals(
                TransactionStatus.FAILED,
                transaction.getStatus()
        );

        assertEquals(
                "Insufficient balance",
                transaction.getFailureReason()
        );

        assertNotNull(transaction.getCompletedAt());
    }

    @Test
    void successfulTransactionShouldNotBecomeFailed() {

        transaction.markSuccess();

        assertThrows(
                IllegalStateException.class,
                () -> transaction.markFailed("Test failure")
        );
    }

    @Test
    void failedTransactionShouldNotBecomeSuccessful() {

        transaction.markFailed("Test failure");

        assertThrows(
                IllegalStateException.class,
                transaction::markSuccess
        );
    }

    @Test
    void failedTransactionShouldRequireFailureReason() {

        assertThrows(
                IllegalArgumentException.class,
                () -> transaction.markFailed("")
        );

        assertEquals(
                TransactionStatus.PENDING,
                transaction.getStatus()
        );
    }
}