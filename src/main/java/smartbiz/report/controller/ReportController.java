package smartbiz.report.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import smartbiz.inventory.dto.InventoryResponse;
import smartbiz.report.dto.ReportDtos.Dashboard;
import smartbiz.report.dto.ReportDtos.ExpenseSummary;
import smartbiz.report.dto.ReportDtos.ProfitLoss;
import smartbiz.report.dto.ReportDtos.PurchaseSummary;
import smartbiz.report.dto.ReportDtos.Receivables;
import smartbiz.report.dto.ReportDtos.SalesSummary;
import smartbiz.report.dto.ReportGroupBy;
import smartbiz.report.service.ReportService;

@RestController
@RequestMapping("/api")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/reports/sales-summary")
    public ResponseEntity<SalesSummary> salesSummary(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            @RequestParam(defaultValue = "DAY") ReportGroupBy groupBy,
            @RequestParam(defaultValue = "5") int topProducts) {

        if (topProducts < 1 || topProducts > 20) {
            throw new IllegalArgumentException("topProducts must be between 1 and 20");
        }

        DateRange range = resolveRange(fromDate, toDate);

        return ResponseEntity.ok(
                reportService.getSalesSummary(range.from(), range.to(), groupBy, topProducts));
    }

    @GetMapping("/reports/purchase-summary")
    public ResponseEntity<PurchaseSummary> purchaseSummary(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) {

        DateRange range = resolveRange(fromDate, toDate);

        return ResponseEntity.ok(reportService.getPurchaseSummary(range.from(), range.to()));
    }

    @GetMapping("/reports/profit-loss")
    public ResponseEntity<ProfitLoss> profitLoss(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) {

        DateRange range = resolveRange(fromDate, toDate);

        return ResponseEntity.ok(reportService.getProfitLoss(range.from(), range.to()));
    }

    @GetMapping("/reports/receivables")
    public ResponseEntity<Receivables> receivables(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) {

        if (fromDate != null && toDate != null && fromDate.isAfter(toDate)) {
            throw new IllegalArgumentException("fromDate cannot be after toDate");
        }

        return ResponseEntity.ok(reportService.getReceivables(fromDate, toDate));
    }

    @GetMapping("/reports/low-stock")
    public ResponseEntity<List<InventoryResponse>> lowStock() {

        return ResponseEntity.ok(reportService.getLowStock());
    }

    @GetMapping("/reports/expense-summary")
    public ResponseEntity<ExpenseSummary> expenseSummary(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            @RequestParam(defaultValue = "DAY") ReportGroupBy groupBy) {

        DateRange range = resolveRange(fromDate, toDate);

        return ResponseEntity.ok(
                reportService.getExpenseSummary(range.from(), range.to(), groupBy));
    }

    @GetMapping("/dashboard")
    public ResponseEntity<Dashboard> dashboard() {

        return ResponseEntity.ok(reportService.getDashboard());
    }

    private record DateRange(LocalDate from, LocalDate to) {
    }

    private DateRange resolveRange(LocalDate fromDate, LocalDate toDate) {

        LocalDate to = (toDate == null) ? LocalDate.now() : toDate;
        LocalDate from = (fromDate == null) ? to.withDayOfMonth(1) : fromDate;

        if (from.isAfter(to)) {
            throw new IllegalArgumentException("fromDate cannot be after toDate");
        }

        return new DateRange(from, to);
    }
}