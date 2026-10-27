package smartbiz.report.service;

import java.time.LocalDate;
import java.util.List;

import smartbiz.inventory.dto.InventoryResponse;
import smartbiz.report.dto.ReportDtos.Dashboard;
import smartbiz.report.dto.ReportDtos.ExpenseSummary;
import smartbiz.report.dto.ReportDtos.ProfitLoss;
import smartbiz.report.dto.ReportDtos.PurchaseSummary;
import smartbiz.report.dto.ReportDtos.Receivables;
import smartbiz.report.dto.ReportDtos.SalesSummary;
import smartbiz.report.dto.ReportGroupBy;

public interface ReportService {

    SalesSummary getSalesSummary(LocalDate from, LocalDate to, ReportGroupBy groupBy, int topProducts);

    PurchaseSummary getPurchaseSummary(LocalDate from, LocalDate to);

    ProfitLoss getProfitLoss(LocalDate from, LocalDate to);

    Receivables getReceivables(LocalDate from, LocalDate to);

    List<InventoryResponse> getLowStock();

    ExpenseSummary getExpenseSummary(LocalDate from, LocalDate to, ReportGroupBy groupBy);

    Dashboard getDashboard();
}