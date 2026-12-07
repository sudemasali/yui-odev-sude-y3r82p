package com.finflow.report.dto;

import java.math.BigDecimal;

public record AccountReportResponse(
        Long accountId,
        String accountNumber,
        BigDecimal currentBalance,
        BigDecimal totalIncoming,
        BigDecimal totalOutgoing,
        BigDecimal netCashFlow,
        long totalTransactions,
        long successfulTransactions,
        long failedTransactions,
        long pendingTransactions,
        BigDecimal successRate
) {
}