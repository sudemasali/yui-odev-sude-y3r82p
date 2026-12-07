package com.finflow.account;

import com.finflow.customer.Customer;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "accounts")
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @Column(name = "account_number", nullable = false,
            unique = true, length = 30)
    private String accountNumber;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal balance;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AccountStatus status;

    @Column(name = "created_at", nullable = false,
            updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected Account() {
    }

    public Account(Customer customer, String accountNumber) {
        this.customer = customer;
        this.accountNumber = accountNumber;
        this.balance = new BigDecimal("0.00");
        this.status = AccountStatus.ACTIVE;
    }

    public void changeStatus(AccountStatus status) {
        this.status = status;
    }

    public void deposit(BigDecimal amount) {
    validateAmount(amount);
    ensureActive();

    BigDecimal newBalance = balance.add(amount);

    if (newBalance.precision() - newBalance.scale() > 17) {
        throw new IllegalArgumentException(
                "Maximum balance exceeded");
    }

    this.balance = newBalance;
}

public void withdraw(BigDecimal amount) {
    validateAmount(amount);
    ensureActive();

    if (balance.compareTo(amount) < 0) {
        throw new IllegalArgumentException(
                "Insufficient balance");
    }

    this.balance = balance.subtract(amount);
}

private void validateAmount(BigDecimal amount) {
    if (amount == null
            || amount.signum() <= 0
            || amount.scale() > 2
            || amount.precision() - amount.scale() > 17) {

        throw new IllegalArgumentException("Invalid amount");
    }
}

private void ensureActive() {
    if (status != AccountStatus.ACTIVE) {
        throw new IllegalArgumentException(
                "Account is not active");
    }
}

    @PrePersist
    private void onCreate() {
        Instant now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    private void onUpdate() {
        updatedAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public Customer getCustomer() {
        return customer;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public AccountStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}