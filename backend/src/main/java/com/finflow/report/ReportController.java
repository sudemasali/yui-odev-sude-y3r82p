package com.finflow.report;

import com.finflow.report.dto.*;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/summary")
    public FinancialSummaryResponse getSummary() {

        return reportService.getSummary();
    }

    @GetMapping("/period")
    public PeriodReportResponse getPeriodReport(
            @RequestParam ReportPeriod period,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate date) {

        return reportService.getPeriodReport(period, date);
    }

    @GetMapping("/accounts/{accountId}")
    public AccountReportResponse getAccountReport(
            @PathVariable Long accountId) {

        return reportService.getAccountReport(accountId);
    }
}