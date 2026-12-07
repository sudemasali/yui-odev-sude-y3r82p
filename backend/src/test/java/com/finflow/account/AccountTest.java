package com.finflow.account;

import com.finflow.customer.Customer;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class AccountTest {

    private Account account;

    @BeforeEach
    void setUp() {

        Customer customer = new Customer(
                "Test",
                "Customer",
                "test@example.com"
        );

        account = new Account(customer, "FF-TEST-001");
    }

    @Test
    void newAccountShouldHaveZeroBalance() {

        assertEquals(
                new BigDecimal("0.00"),
                account.getBalance()
        );

        assertEquals(
                AccountStatus.ACTIVE,
                account.getStatus()
        );
    }

    @Test
    void depositShouldIncreaseBalance() {

        account.deposit(new BigDecimal("100.00"));

        assertEquals(
                new BigDecimal("100.00"),
                account.getBalance()
        );
    }

    @Test
    void withdrawalShouldDecreaseBalance() {

        account.deposit(new BigDecimal("100.00"));
        account.withdraw(new BigDecimal("40.00"));

        assertEquals(
                new BigDecimal("60.00"),
                account.getBalance()
        );
    }

    @Test
    void withdrawalShouldFailWhenBalanceIsInsufficient() {

        account.deposit(new BigDecimal("100.00"));

        assertThrows(
                IllegalArgumentException.class,
                () -> account.withdraw(new BigDecimal("150.00"))
        );

        assertEquals(
                new BigDecimal("100.00"),
                account.getBalance()
        );
    }

    @Test
    void depositShouldRejectNegativeAmount() {

        assertThrows(
                IllegalArgumentException.class,
                () -> account.deposit(new BigDecimal("-10.00"))
        );
    }

    @Test
    void depositShouldRejectZeroAmount() {

        assertThrows(
                IllegalArgumentException.class,
                () -> account.deposit(BigDecimal.ZERO)
        );
    }

    @Test
    void depositShouldRejectExcessivePrecision() {

        assertThrows(
                IllegalArgumentException.class,
                () -> account.deposit(new BigDecimal("10.123"))
        );
    }

    @Test
    void passiveAccountShouldRejectDeposit() {

        account.changeStatus(AccountStatus.PASSIVE);

        assertThrows(
                IllegalArgumentException.class,
                () -> account.deposit(new BigDecimal("100.00"))
        );
    }

    @Test
    void passiveAccountShouldRejectWithdrawal() {

        account.deposit(new BigDecimal("100.00"));
        account.changeStatus(AccountStatus.PASSIVE);

        assertThrows(
                IllegalArgumentException.class,
                () -> account.withdraw(new BigDecimal("50.00"))
        );

        assertEquals(
                new BigDecimal("100.00"),
                account.getBalance()
        );
    }

    @Test
    void depositShouldRejectBalanceOverflow() {

        account.deposit(
                new BigDecimal("99999999999999999.99")
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> account.deposit(new BigDecimal("0.01"))
        );
    }
}