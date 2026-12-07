package com.finflow.transaction;

import com.finflow.account.Account;
import com.finflow.account.AccountRepository;
import com.finflow.account.AccountStatus;
import com.finflow.customer.Customer;

import com.finflow.transaction.dto.DepositRequest;
import com.finflow.transaction.dto.WithdrawalRequest;
import com.finflow.transaction.dto.TransferRequest;
import com.finflow.transaction.dto.TransactionResponse;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TransactionServiceTest {

    private TransactionRepository transactionRepository;
    private AccountRepository accountRepository;
    private TransactionService transactionService;

    private Account sourceAccount;
    private Account targetAccount;

    @BeforeEach
    void setUp() {

        transactionRepository =
                mock(TransactionRepository.class);

        accountRepository =
                mock(AccountRepository.class);

        transactionService = new TransactionService(
                transactionRepository,
                accountRepository
        );

        Customer customer = new Customer(
                "Test", "Customer", "test@example.com"
        );

        sourceAccount = new Account(
                customer, "FF-TEST-001"
        );

        targetAccount = new Account(
                customer, "FF-TEST-002"
        );

        sourceAccount.deposit(new BigDecimal("500.00"));

        when(accountRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(sourceAccount));

        when(accountRepository.findByIdForUpdate(2L))
                .thenReturn(Optional.of(targetAccount));

        when(transactionRepository.saveAndFlush(
                any(Transaction.class)))
                .thenAnswer(invocation ->
                        invocation.getArgument(0));
    }

    @Test
    void depositShouldSucceed() {

        TransactionResponse response =
                transactionService.deposit(
                        new DepositRequest(
                                1L,
                                new BigDecimal("100.00")
                        )
                );

        assertEquals(
                TransactionStatus.SUCCESS,
                response.status()
        );

        assertEquals(
                new BigDecimal("600.00"),
                sourceAccount.getBalance()
        );

        verify(transactionRepository)
                .saveAndFlush(any(Transaction.class));
    }

    @Test
    void withdrawalShouldFailWhenBalanceIsInsufficient() {

        TransactionResponse response =
                transactionService.withdraw(
                        new WithdrawalRequest(
                                1L,
                                new BigDecimal("700.00")
                        )
                );

        assertEquals(
                TransactionStatus.FAILED,
                response.status()
        );

        assertEquals(
                "Insufficient balance",
                response.failureReason()
        );

        assertEquals(
                new BigDecimal("500.00"),
                sourceAccount.getBalance()
        );

        verify(transactionRepository)
                .saveAndFlush(any(Transaction.class));
    }

    @Test
    void transferShouldUpdateBothBalances() {

        TransactionResponse response =
                transactionService.transfer(
                        new TransferRequest(
                                1L,
                                2L,
                                new BigDecimal("200.00")
                        )
                );

        assertEquals(
                TransactionStatus.SUCCESS,
                response.status()
        );

        assertEquals(
                new BigDecimal("300.00"),
                sourceAccount.getBalance()
        );

        assertEquals(
                new BigDecimal("200.00"),
                targetAccount.getBalance()
        );
    }

    @Test
    void transferShouldFailWhenTargetIsPassive() {

        targetAccount.changeStatus(AccountStatus.PASSIVE);

        TransactionResponse response =
                transactionService.transfer(
                        new TransferRequest(
                                1L,
                                2L,
                                new BigDecimal("200.00")
                        )
                );

        assertEquals(
                TransactionStatus.FAILED,
                response.status()
        );

        assertEquals(
                new BigDecimal("500.00"),
                sourceAccount.getBalance()
        );

        assertEquals(
                new BigDecimal("0.00"),
                targetAccount.getBalance()
        );
    }

    @Test
    void transferToSameAccountShouldBeRejected() {

        assertThrows(
                IllegalArgumentException.class,
                () -> transactionService.transfer(
                        new TransferRequest(
                                1L,
                                1L,
                                new BigDecimal("100.00")
                        )
                )
        );

        verifyNoInteractions(accountRepository);
        verifyNoInteractions(transactionRepository);
    }

    @Test
    void transferShouldLockAccountsInAscendingIdOrder() {

        targetAccount.deposit(new BigDecimal("100.00"));

        TransactionResponse response =
                transactionService.transfer(
                        new TransferRequest(
                                2L,
                                1L,
                                new BigDecimal("50.00")
                        )
                );

        InOrder order = inOrder(accountRepository);

        order.verify(accountRepository)
                .findByIdForUpdate(1L);

        order.verify(accountRepository)
                .findByIdForUpdate(2L);

        assertEquals(
                TransactionStatus.SUCCESS,
                response.status()
        );

        assertEquals(
                new BigDecimal("550.00"),
                sourceAccount.getBalance()
        );

        assertEquals(
                new BigDecimal("50.00"),
                targetAccount.getBalance()
        );
    }
}