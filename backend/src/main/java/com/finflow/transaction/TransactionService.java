package com.finflow.transaction;

import com.finflow.account.Account;
import com.finflow.account.AccountRepository;
import com.finflow.account.AccountStatus;

import com.finflow.transaction.dto.DepositRequest;
import com.finflow.transaction.dto.WithdrawalRequest;
import com.finflow.transaction.dto.TransferRequest;
import com.finflow.transaction.dto.TransactionResponse;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

@Service
public class TransactionService {

    private static final BigDecimal MAX_BALANCE =
            new BigDecimal("99999999999999999.99");

    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;

    public TransactionService(
            TransactionRepository transactionRepository,
            AccountRepository accountRepository) {

        this.transactionRepository = transactionRepository;
        this.accountRepository = accountRepository;
    }

    @Transactional
    public TransactionResponse deposit(DepositRequest request) {

        BigDecimal amount = validateAmount(request.amount());

        Account account = findAccountForUpdate(request.accountId());

        Transaction transaction = new Transaction(
                null,
                account,
                amount,
                TransactionType.DEPOSIT
        );

        if (account.getStatus() != AccountStatus.ACTIVE) {
            return fail(transaction, "Account is not active");
        }

        if (exceedsMaximumBalance(account, amount)) {
            return fail(transaction, "Maximum balance exceeded");
        }

        account.deposit(amount);

        transaction.markSuccess();

        return saveAndRespond(transaction);
    }

    @Transactional
    public TransactionResponse withdraw(WithdrawalRequest request) {

        BigDecimal amount = validateAmount(request.amount());

        Account account = findAccountForUpdate(request.accountId());

        Transaction transaction = new Transaction(
                account,
                null,
                amount,
                TransactionType.WITHDRAWAL
        );

        if (account.getStatus() != AccountStatus.ACTIVE) {
            return fail(transaction, "Account is not active");
        }

        if (account.getBalance().compareTo(amount) < 0) {
            return fail(transaction, "Insufficient balance");
        }

        account.withdraw(amount);

        transaction.markSuccess();

        return saveAndRespond(transaction);
    }

    @Transactional
    public TransactionResponse transfer(TransferRequest request) {

        BigDecimal amount = validateAmount(request.amount());

        Long sourceId = request.sourceAccountId();
        Long targetId = request.targetAccountId();

        if (sourceId.equals(targetId)) {
            throw new IllegalArgumentException(
                    "Source and target accounts must be different");
        }

        Long firstId = Math.min(sourceId, targetId);
        Long secondId = Math.max(sourceId, targetId);

        Account firstAccount = findAccountForUpdate(firstId);
        Account secondAccount = findAccountForUpdate(secondId);

        Account sourceAccount = sourceId.equals(firstId)
                ? firstAccount : secondAccount;

        Account targetAccount = targetId.equals(firstId)
                ? firstAccount : secondAccount;

        Transaction transaction = new Transaction(
                sourceAccount,
                targetAccount,
                amount,
                TransactionType.TRANSFER
        );

        if (sourceAccount.getStatus() != AccountStatus.ACTIVE) {
            return fail(transaction, "Source account is not active");
        }

        if (targetAccount.getStatus() != AccountStatus.ACTIVE) {
            return fail(transaction, "Target account is not active");
        }

        if (sourceAccount.getBalance().compareTo(amount) < 0) {
            return fail(transaction, "Insufficient balance");
        }

        if (exceedsMaximumBalance(targetAccount, amount)) {
            return fail(transaction, "Maximum target balance exceeded");
        }

        sourceAccount.withdraw(amount);
        targetAccount.deposit(amount);

        transaction.markSuccess();

        return saveAndRespond(transaction);
    }

    @Transactional(readOnly = true)
    public TransactionResponse getTransaction(UUID transactionNumber) {

        Transaction transaction = transactionRepository
                .findByTransactionNumber(transactionNumber)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Transaction not found"));

        return toResponse(transaction);
    }

    private Account findAccountForUpdate(Long id) {

        return accountRepository.findByIdForUpdate(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Account not found: " + id));
    }

    private boolean exceedsMaximumBalance(
            Account account, BigDecimal amount) {

        return account.getBalance()
                .add(amount)
                .compareTo(MAX_BALANCE) > 0;
    }

    private BigDecimal validateAmount(BigDecimal amount) {

        if (amount == null
                || amount.signum() <= 0
                || amount.scale() > 2
                || amount.compareTo(MAX_BALANCE) > 0) {

            throw new IllegalArgumentException("Invalid amount");
        }

        return amount.setScale(2, RoundingMode.UNNECESSARY);
    }

    private TransactionResponse fail(
            Transaction transaction, String reason) {

        transaction.markFailed(reason);

        return saveAndRespond(transaction);
    }

    private TransactionResponse saveAndRespond(
            Transaction transaction) {

        Transaction savedTransaction =
                transactionRepository.saveAndFlush(transaction);

        return toResponse(savedTransaction);
    }

    private TransactionResponse toResponse(Transaction transaction) {

        return new TransactionResponse(
                transaction.getId(),
                transaction.getTransactionNumber(),

                transaction.getSourceAccount() == null
                        ? null
                        : transaction.getSourceAccount().getId(),

                transaction.getTargetAccount() == null
                        ? null
                        : transaction.getTargetAccount().getId(),

                transaction.getAmount(),
                transaction.getType(),
                transaction.getStatus(),
                transaction.getFailureReason(),
                transaction.getCreatedAt(),
                transaction.getCompletedAt()
        );
    }
}