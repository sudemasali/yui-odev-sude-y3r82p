package com.finflow.report;

import com.finflow.account.Account;
import com.finflow.account.AccountRepository;
import com.finflow.report.dto.*;
import com.finflow.transaction.TransactionRepository;
import com.finflow.transaction.TransactionRepository.TransactionAggregate;
import com.finflow.transaction.TransactionStatus;
import com.finflow.transaction.TransactionType;

import com.finflow.exception.ResourceNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Isolation;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.*;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional(
        readOnly = true,
        isolation = Isolation.REPEATABLE_READ
)
public class ReportService {

    private static final ZoneId REPORT_ZONE =
            ZoneId.of("Europe/Istanbul");

    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;

    public ReportService(
            TransactionRepository transactionRepository,
            AccountRepository accountRepository) {

        this.transactionRepository = transactionRepository;
        this.accountRepository = accountRepository;
    }

    public FinancialSummaryResponse getSummary() {

        return buildSummary(
                transactionRepository.summarizeAll()
        );
    }

    public PeriodReportResponse getPeriodReport(
            ReportPeriod period,
            LocalDate date) {

        LocalDate referenceDate = date == null
                ? LocalDate.now(REPORT_ZONE)
                : date;

        LocalDate start;
        LocalDate end;

        switch (period) {

            case DAILY -> {
                start = referenceDate;
                end = start.plusDays(1);
            }

            case WEEKLY -> {
                start = referenceDate.with(
                        TemporalAdjusters.previousOrSame(
                                DayOfWeek.MONDAY));
                end = start.plusWeeks(1);
            }

            case MONTHLY -> {
                start = referenceDate.withDayOfMonth(1);
                end = start.plusMonths(1);
            }

            default -> throw new IllegalArgumentException(
                    "Invalid report period");
        }

        Instant startDate = start
                .atStartOfDay(REPORT_ZONE)
                .toInstant();

        Instant endDate = end
                .atStartOfDay(REPORT_ZONE)
                .toInstant();

        FinancialSummaryResponse summary = buildSummary(
                transactionRepository.summarizeBetween(
                        startDate, endDate)
        );

        return new PeriodReportResponse(
                period,
                startDate,
                endDate,
                summary
        );
    }

    public AccountReportResponse getAccountReport(
            Long accountId) {

        Account account = accountRepository.findById(accountId)
        .orElseThrow(() ->
                new ResourceNotFoundException(
                        "Account not found"));

        List<TransactionAggregate> incoming =
                transactionRepository.summarizeIncoming(accountId);

        List<TransactionAggregate> outgoing =
                transactionRepository.summarizeOutgoing(accountId);

        List<TransactionAggregate> all =
                new ArrayList<>(incoming);

        all.addAll(outgoing);

        BigDecimal totalIncoming =
                sumSuccessful(incoming, null);

        BigDecimal totalOutgoing =
                sumSuccessful(outgoing, null);

        long successful = count(
                all, TransactionStatus.SUCCESS);

        long failed = count(
                all, TransactionStatus.FAILED);

        long pending = count(
                all, TransactionStatus.PENDING);

        long total = successful + failed + pending;

        return new AccountReportResponse(
                account.getId(),
                account.getAccountNumber(),
                account.getBalance(),
                totalIncoming,
                totalOutgoing,
                totalIncoming.subtract(totalOutgoing),
                total,
                successful,
                failed,
                pending,
                calculateSuccessRate(successful, total)
        );
    }

    private FinancialSummaryResponse buildSummary(
            List<TransactionAggregate> rows) {

        BigDecimal deposits = sumSuccessful(
                rows, TransactionType.DEPOSIT);

        BigDecimal withdrawals = sumSuccessful(
                rows, TransactionType.WITHDRAWAL);

        BigDecimal transfers = sumSuccessful(
                rows, TransactionType.TRANSFER);

        long successful = count(
                rows, TransactionStatus.SUCCESS);

        long failed = count(
                rows, TransactionStatus.FAILED);

        long pending = count(
                rows, TransactionStatus.PENDING);

        long total = successful + failed + pending;

        return new FinancialSummaryResponse(
                total,
                successful,
                failed,
                pending,
                deposits,
                withdrawals,
                transfers,
                deposits.subtract(withdrawals),
                calculateSuccessRate(successful, total)
        );
    }

    private BigDecimal sumSuccessful(
            List<TransactionAggregate> rows,
            TransactionType type) {

        return rows.stream()
                .filter(row ->
                        row.getStatus() == TransactionStatus.SUCCESS)
                .filter(row ->
                        type == null || row.getType() == type)
                .map(TransactionAggregate::getTotalAmount)
                .reduce(new BigDecimal("0.00"), BigDecimal::add);
    }

    private long count(
            List<TransactionAggregate> rows,
            TransactionStatus status) {

        return rows.stream()
                .filter(row -> row.getStatus() == status)
                .mapToLong(TransactionAggregate::getTransactionCount)
                .sum();
    }

    private BigDecimal calculateSuccessRate(
            long successful,
            long total) {

        if (total == 0) {
            return new BigDecimal("0.00");
        }

        return BigDecimal.valueOf(successful)
                .multiply(BigDecimal.valueOf(100))
                .divide(
                        BigDecimal.valueOf(total),
                        2,
                        RoundingMode.HALF_UP
                );
    }
}