package com.finflow.report.dto;

import java.math.BigDecimal;

public record FinancialSummaryResponse(
        long totalTransactions,
        long successfulTransactions,
        long failedTransactions,
        long pendingTransactions,
        BigDecimal totalDeposits,
        BigDecimal totalWithdrawals,
        BigDecimal totalTransfers,
        BigDecimal netCashFlow,
        BigDecimal successRate
) {
}