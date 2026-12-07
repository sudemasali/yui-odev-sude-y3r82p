package com.finflow.report.dto;

import com.finflow.report.ReportPeriod;

import java.time.Instant;

public record PeriodReportResponse(
        ReportPeriod period,
        Instant startDate,
        Instant endDate,
        FinancialSummaryResponse summary
) {
}