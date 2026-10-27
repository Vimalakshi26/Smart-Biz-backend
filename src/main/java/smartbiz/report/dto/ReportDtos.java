package smartbiz.report.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import smartbiz.payment.entity.PaymentMethod;
import smartbiz.purchase.entity.PurchaseStatus;


public final class ReportDtos {

    private ReportDtos() {
    }

    public record SalesPeriod(String period, long orders,
                              BigDecimal subtotal, BigDecimal tax, BigDecimal total) {
    }

    public record TopProduct(Long productId, String sku, String name,
                             long quantitySold, BigDecimal revenue) {
    }

    public record SalesSummary(LocalDate fromDate, LocalDate toDate, ReportGroupBy groupBy,
                               long orderCount, long cancelledCount, long unitsSold,
                               BigDecimal subtotal, BigDecimal tax, BigDecimal total,
                               BigDecimal averageOrderValue,
                               List<SalesPeriod> series, List<TopProduct> topProducts) {
    }

    public record StatusTotal(PurchaseStatus status, long orders, BigDecimal total) {
    }

    public record SupplierTotal(Long supplierId, String name, long orders, BigDecimal total) {
    }

    public record PurchaseSummary(LocalDate fromDate, LocalDate toDate,
                                  List<StatusTotal> byStatus,
                                  BigDecimal receivedTotal, BigDecimal openOrdersTotal,
                                  List<SupplierTotal> topSuppliers) {
    }


    public record CategoryTotal(Long categoryId, String name, long entries,
                                BigDecimal total, BigDecimal percentage) {
    }

    public record MethodTotal(PaymentMethod method, long entries, BigDecimal total) {
    }

    public record ExpensePeriod(String period, long entries, BigDecimal total) {
    }

    public record ExpenseSummary(LocalDate fromDate, LocalDate toDate, ReportGroupBy groupBy,
                                 long entries, BigDecimal total,
                                 List<CategoryTotal> byCategory, List<MethodTotal> byMethod,
                                 List<ExpensePeriod> series) {
    }

    public record ProfitLoss(LocalDate fromDate, LocalDate toDate, long salesCount,
                             BigDecimal revenue, BigDecimal costOfGoodsSold,
                             BigDecimal grossProfit, BigDecimal grossMarginPercent,
                             BigDecimal operatingExpenses,
                             BigDecimal netProfit, BigDecimal netMarginPercent,
                             List<CategoryTotal> expensesByCategory,
                             BigDecimal taxCollected, BigDecimal paymentsReceived,
                             BigDecimal purchasesReceived, String formula) {
    }

    public record AgingBucket(String bucket, long invoices, BigDecimal amount) {
    }

    public record CustomerReceivable(Long customerId, String customerName, long invoices,
                                     BigDecimal outstanding, BigDecimal overdue) {
    }

    public record Receivables(LocalDate asOfDate, LocalDate fromDate, LocalDate toDate,
                              BigDecimal totalOutstanding, long invoiceCount,
                              BigDecimal overdueAmount, long overdueCount,
                              List<AgingBucket> aging, List<CustomerReceivable> byCustomer) {
    }


    public record DailyRevenue(LocalDate date, long orders, BigDecimal revenue) {
    }

    public record Dashboard(LocalDate asOfDate,
                            long ordersToday, BigDecimal revenueToday,
                            BigDecimal monthRevenue, BigDecimal monthGrossProfit,
                            BigDecimal monthExpenses, BigDecimal monthNetProfit,
                            BigDecimal receivablesOutstanding, BigDecimal receivablesOverdue,
                            long lowStockCount, BigDecimal stockValueAtCost,
                            long openPurchaseOrders, BigDecimal openPurchaseValue,
                            List<DailyRevenue> revenueLast7Days,
                            List<TopProduct> topProductsThisMonth) {
    }
}