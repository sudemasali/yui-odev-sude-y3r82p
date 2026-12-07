package com.finflow.transaction;

import com.finflow.account.Account;
import com.finflow.account.AccountRepository;
import com.finflow.customer.Customer;
import com.finflow.customer.CustomerRepository;
import com.finflow.transaction.dto.DepositRequest;
import com.finflow.transaction.dto.TransferRequest;
import com.finflow.transaction.dto.TransactionResponse;
import com.finflow.transaction.dto.WithdrawalRequest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;


import java.math.BigDecimal;
import java.util.UUID;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Testcontainers
class TransactionIntegrationTest {

    @Container
    static final PostgreSQLContainer postgres =
            new PostgreSQLContainer("postgres:17")
                    .withDatabaseName("finflow_test")
                    .withUsername("test_user")
                    .withPassword("test_password");

    @DynamicPropertySource
    static void configureDatabase(
            DynamicPropertyRegistry registry) {

        registry.add(
                "spring.datasource.url",
                postgres::getJdbcUrl
        );

        registry.add(
                "spring.datasource.username",
                postgres::getUsername
        );

        registry.add(
                "spring.datasource.password",
                postgres::getPassword
        );
    }

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private TransactionService transactionService;

    @Autowired
    private PlatformTransactionManager transactionManager;

    private Long sourceAccountId;
    private Long targetAccountId;

    @BeforeEach
    void setUp() {

        Customer customer = customerRepository.saveAndFlush(
                new Customer(
                        "Integration",
                        "Test",
                        UUID.randomUUID() + "@example.com"
                )
        );

        Account source = accountRepository.saveAndFlush(
                new Account(
                        customer,
                        generateAccountNumber()
                )
        );

        Account target = accountRepository.saveAndFlush(
                new Account(
                        customer,
                        generateAccountNumber()
                )
        );

        sourceAccountId = source.getId();
        targetAccountId = target.getId();

        transactionService.deposit(
                new DepositRequest(
                        sourceAccountId,
                        new BigDecimal("500.00")
                )
        );
    }

    @Test
    void transferShouldPersistBothBalances() {

        TransactionResponse response =
                transactionService.transfer(
                        new TransferRequest(
                                sourceAccountId,
                                targetAccountId,
                                new BigDecimal("200.00")
                        )
                );

        assertEquals(
                TransactionStatus.SUCCESS,
                response.status()
        );

        assertEquals(
                new BigDecimal("300.00"),
                getBalance(sourceAccountId)
        );

        assertEquals(
                new BigDecimal("200.00"),
                getBalance(targetAccountId)
        );

        Transaction savedTransaction = transactionRepository
                .findByTransactionNumber(
                        response.transactionNumber())
                .orElseThrow();

        assertEquals(
                TransactionStatus.SUCCESS,
                savedTransaction.getStatus()
        );
    }

    @Test
    void failedTransferShouldPreserveBalancesAndHistory() {

        TransactionResponse response =
                transactionService.transfer(
                        new TransferRequest(
                                sourceAccountId,
                                targetAccountId,
                                new BigDecimal("700.00")
                        )
                );

        assertEquals(
                TransactionStatus.FAILED,
                response.status()
        );

        assertEquals(
                new BigDecimal("500.00"),
                getBalance(sourceAccountId)
        );

        assertEquals(
                new BigDecimal("0.00"),
                getBalance(targetAccountId)
        );

        Transaction savedTransaction = transactionRepository
                .findByTransactionNumber(
                        response.transactionNumber())
                .orElseThrow();

        assertEquals(
                TransactionStatus.FAILED,
                savedTransaction.getStatus()
        );

        assertEquals(
                "Insufficient balance",
                savedTransaction.getFailureReason()
        );
    }

    @Test
void concurrentWithdrawalsShouldNotOverspend()
        throws Exception {

    ExecutorService executor =
            Executors.newFixedThreadPool(2);

    CountDownLatch ready = new CountDownLatch(2);
    CountDownLatch start = new CountDownLatch(1);

    Callable<TransactionResponse> withdrawal = () -> {

        ready.countDown();
        start.await();

        return transactionService.withdraw(
                new WithdrawalRequest(
                        sourceAccountId,
                        new BigDecimal("400.00")
                )
        );
    };

    try {

        Future<TransactionResponse> first =
                executor.submit(withdrawal);

        Future<TransactionResponse> second =
                executor.submit(withdrawal);

        assertTrue(ready.await(10, TimeUnit.SECONDS));

        start.countDown();

        TransactionResponse result1 =
                first.get(15, TimeUnit.SECONDS);

        TransactionResponse result2 =
                second.get(15, TimeUnit.SECONDS);

        assertNotEquals(
                result1.status(),
                result2.status()
        );

        assertTrue(
                result1.status() == TransactionStatus.SUCCESS
                || result2.status() == TransactionStatus.SUCCESS
        );

        assertTrue(
                result1.status() == TransactionStatus.FAILED
                || result2.status() == TransactionStatus.FAILED
        );

        assertEquals(
                new BigDecimal("100.00"),
                getBalance(sourceAccountId)
        );

    } finally {
        executor.shutdownNow();
    }
}

@Test
void transferShouldRollbackWhenTransactionFails() {

    TransactionTemplate template =
            new TransactionTemplate(transactionManager);

    AtomicReference<UUID> transactionNumber =
            new AtomicReference<>();

    long initialTransactionCount =
            transactionRepository.count();

    IllegalStateException exception = assertThrows(
            IllegalStateException.class,
            () -> template.executeWithoutResult(status -> {

                TransactionResponse response =
                        transactionService.transfer(
                                new TransferRequest(
                                        sourceAccountId,
                                        targetAccountId,
                                        new BigDecimal("200.00")
                                )
                        );

                transactionNumber.set(
                        response.transactionNumber()
                );

                assertEquals(
                        TransactionStatus.SUCCESS,
                        response.status()
                );

                throw new IllegalStateException(
                        "Simulated system failure"
                );
            })
    );

    assertEquals(
            "Simulated system failure",
            exception.getMessage()
    );

    assertEquals(
            new BigDecimal("500.00"),
            getBalance(sourceAccountId)
    );

    assertEquals(
            new BigDecimal("0.00"),
            getBalance(targetAccountId)
    );

    assertEquals(
            initialTransactionCount,
            transactionRepository.count()
    );

    assertNotNull(transactionNumber.get());

    assertTrue(
            transactionRepository.findByTransactionNumber(
                    transactionNumber.get()
            ).isEmpty()
    );
}

    private BigDecimal getBalance(Long accountId) {

        return accountRepository.findById(accountId)
                .orElseThrow()
                .getBalance();
    }

    private String generateAccountNumber() {

        return "FF-" + UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 24);
    }
}