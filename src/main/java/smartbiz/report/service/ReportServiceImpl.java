package smartbiz.report.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import smartbiz.inventory.dto.InventoryResponse;
import smartbiz.inventory.service.InventoryService;
import smartbiz.invoice.entity.InvoiceStatus;
import smartbiz.purchase.entity.PurchaseStatus;
import smartbiz.report.dto.ReportDtos.AgingBucket;
import smartbiz.report.dto.ReportDtos.CategoryTotal;
import smartbiz.report.dto.ReportDtos.CustomerReceivable;
import smartbiz.report.dto.ReportDtos.DailyRevenue;
import smartbiz.report.dto.ReportDtos.Dashboard;
import smartbiz.report.dto.ReportDtos.ExpensePeriod;
import smartbiz.report.dto.ReportDtos.ExpenseSummary;
import smartbiz.report.dto.ReportDtos.MethodTotal;
import smartbiz.report.dto.ReportDtos.ProfitLoss;
import smartbiz.report.dto.ReportDtos.PurchaseSummary;
import smartbiz.report.dto.ReportDtos.Receivables;
import smartbiz.report.dto.ReportDtos.SalesPeriod;
import smartbiz.report.dto.ReportDtos.SalesSummary;
import smartbiz.report.dto.ReportDtos.StatusTotal;
import smartbiz.report.dto.ReportDtos.SupplierTotal;
import smartbiz.report.dto.ReportDtos.TopProduct;
import smartbiz.report.dto.ReportGroupBy;
import smartbiz.report.repository.ReportRepository;
import smartbiz.report.repository.ReportRepository.ExpenseDayView;
import smartbiz.report.repository.ReportRepository.OpenInvoiceView;
import smartbiz.report.repository.ReportRepository.PurchaseStatusView;
import smartbiz.report.repository.ReportRepository.SalesDayView;
import smartbiz.report.repository.ReportRepository.SalesItemTotalsView;
import smartbiz.report.repository.ReportRepository.SalesTotalsView;
import smartbiz.report.repository.ReportRepository.TotalsView;
import smartbiz.sales.entity.SaleStatus;

@Service
@Transactional(readOnly = true)
public class ReportServiceImpl implements ReportService {

    private static final BigDecimal ZERO = BigDecimal.ZERO.setScale(2);
    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private static final String PROFIT_FORMULA =
            "Net profit = Revenue (CONFIRMED sales, before tax) "
            + "- Cost of goods sold (quantity x cost price copied onto each sale item at sale time) "
            + "- Operating expenses (expenses dated in the range). "
            + "Cancelled sales are excluded. Purchases are stock, not an expense.";

    private static final String[] AGING_LABELS = {
            "Not yet due", "1-30 days overdue", "31-60 days overdue",
            "61-90 days overdue", "Over 90 days overdue"};

    private final ReportRepository reportRepository;
    private final InventoryService inventoryService;

    public ReportServiceImpl(ReportRepository reportRepository, InventoryService inventoryService) {
        this.reportRepository = reportRepository;
        this.inventoryService = inventoryService;
    }

    @Override
    public SalesSummary getSalesSummary(LocalDate from, LocalDate to,
                                        ReportGroupBy groupBy, int topProducts) {

        SalesTotalsView totals = reportRepository.salesTotals(SaleStatus.CONFIRMED, from, to);
        SalesItemTotalsView items = reportRepository.salesItemTotals(SaleStatus.CONFIRMED, from, to);

        long orders = count(totals.getOrders());
        BigDecimal total = money(totals.getTotal());
        BigDecimal average = (orders == 0)
                ? ZERO
                : total.divide(BigDecimal.valueOf(orders), 2, RoundingMode.HALF_UP);

        List<TopProduct> top = toTopProducts(
                reportRepository.topProducts(SaleStatus.CONFIRMED, from, to, PageRequest.of(0, topProducts)));

        return new SalesSummary(
                from, to, groupBy,
                orders,
                reportRepository.countSales(SaleStatus.CANCELLED, from, to),
                count(items.getUnits()),
                money(totals.getSubtotal()),
                money(totals.getTax()),
                total,
                average,
                salesSeries(reportRepository.salesByDay(SaleStatus.CONFIRMED, from, to), groupBy),
                top);
    }

    private List<SalesPeriod> salesSeries(List<SalesDayView> rows, ReportGroupBy groupBy) {

        Map<String, SalesPeriod> merged = new LinkedHashMap<>();

        for (SalesDayView row : rows) {
            String key = periodKey(row.getPeriodDate(), groupBy);

            SalesPeriod next = new SalesPeriod(key, count(row.getOrders()),
                    money(row.getSubtotal()), money(row.getTax()), money(row.getTotal()));

            merged.merge(key, next, (a, b) -> new SalesPeriod(key,
                    a.orders() + b.orders(),
                    a.subtotal().add(b.subtotal()),
                    a.tax().add(b.tax()),
                    a.total().add(b.total())));
        }

        return new ArrayList<>(merged.values());
    }

    private List<TopProduct> toTopProducts(List<ReportRepository.TopProductView> rows) {
        return rows.stream()
                .map(v -> new TopProduct(v.getProductId(), v.getSku(), v.getName(),
                        count(v.getQuantitySold()), money(v.getRevenue())))
                .toList();
    }

    @Override
    public PurchaseSummary getPurchaseSummary(LocalDate from, LocalDate to) {

        List<StatusTotal> byStatus = purchasesByStatus(from, to);

        List<SupplierTotal> suppliers = reportRepository
                .topSuppliers(PurchaseStatus.RECEIVED, from, to, PageRequest.of(0, 5)).stream()
                .map(v -> new SupplierTotal(v.getSupplierId(), v.getName(),
                        count(v.getOrders()), money(v.getTotal())))
                .toList();

        return new PurchaseSummary(from, to, byStatus,
                statusTotal(byStatus, PurchaseStatus.RECEIVED),
                statusTotal(byStatus, PurchaseStatus.ORDERED),
                suppliers);
    }

    private List<StatusTotal> purchasesByStatus(LocalDate from, LocalDate to) {

        Map<PurchaseStatus, PurchaseStatusView> rows = new EnumMap<>(PurchaseStatus.class);
        for (PurchaseStatusView row : reportRepository.purchaseTotalsByStatus(from, to)) {
            rows.put(row.getStatus(), row);
        }

        List<StatusTotal> result = new ArrayList<>();
        for (PurchaseStatus status : PurchaseStatus.values()) {
            PurchaseStatusView row = rows.get(status);
            result.add(new StatusTotal(status,
                    row == null ? 0 : count(row.getOrders()),
                    row == null ? ZERO : money(row.getTotal())));
        }
        return result;
    }

    private BigDecimal statusTotal(List<StatusTotal> rows, PurchaseStatus status) {
        return rows.stream()
                .filter(r -> r.status() == status)
                .map(StatusTotal::total)
                .findFirst()
                .orElse(ZERO);
    }

    @Override
    public ExpenseSummary getExpenseSummary(LocalDate from, LocalDate to, ReportGroupBy groupBy) {

        TotalsView totals = reportRepository.expenseTotals(from, to);
        BigDecimal total = money(totals.getTotal());

        List<MethodTotal> byMethod = reportRepository.expenseByMethod(from, to).stream()
                .map(v -> new MethodTotal(v.getMethod(), count(v.getEntries()), money(v.getTotal())))
                .toList();

        return new ExpenseSummary(from, to, groupBy,
                count(totals.getEntries()), total,
                expenseCategories(from, to, total),
                byMethod,
                expenseSeries(reportRepository.expenseByDay(from, to), groupBy));
    }

    private List<CategoryTotal> expenseCategories(LocalDate from, LocalDate to, BigDecimal grandTotal) {
        return reportRepository.expenseByCategory(from, to).stream()
                .map(v -> new CategoryTotal(v.getCategoryId(), v.getName(), count(v.getEntries()),
                        money(v.getTotal()), percent(money(v.getTotal()), grandTotal)))
                .toList();
    }

    private List<ExpensePeriod> expenseSeries(List<ExpenseDayView> rows, ReportGroupBy groupBy) {

        Map<String, ExpensePeriod> merged = new LinkedHashMap<>();

        for (ExpenseDayView row : rows) {
            String key = periodKey(row.getPeriodDate(), groupBy);

            ExpensePeriod next = new ExpensePeriod(key, count(row.getEntries()), money(row.getTotal()));

            merged.merge(key, next, (a, b) -> new ExpensePeriod(key,
                    a.entries() + b.entries(), a.total().add(b.total())));
        }

        return new ArrayList<>(merged.values());
    }

    @Override
    public ProfitLoss getProfitLoss(LocalDate from, LocalDate to) {

        SalesTotalsView sales = reportRepository.salesTotals(SaleStatus.CONFIRMED, from, to);
        SalesItemTotalsView items = reportRepository.salesItemTotals(SaleStatus.CONFIRMED, from, to);
        TotalsView expenses = reportRepository.expenseTotals(from, to);

        BigDecimal revenue = money(sales.getSubtotal());
        BigDecimal cogs = money(items.getCogs());
        BigDecimal grossProfit = revenue.subtract(cogs);
        BigDecimal totalExpenses = money(expenses.getTotal());
        BigDecimal netProfit = grossProfit.subtract(totalExpenses);
        BigDecimal paymentsReceived = money(reportRepository.paymentsReceived(
                from.atStartOfDay(), to.plusDays(1).atStartOfDay()));

        BigDecimal purchasesReceived = statusTotal(purchasesByStatus(from, to), PurchaseStatus.RECEIVED);

        return new ProfitLoss(from, to, count(sales.getOrders()),
                revenue, cogs,
                grossProfit, percent(grossProfit, revenue),
                totalExpenses,
                netProfit, percent(netProfit, revenue),
                expenseCategories(from, to, totalExpenses),
                money(sales.getTax()), paymentsReceived, purchasesReceived,
                PROFIT_FORMULA);
    }

    @Override
    public Receivables getReceivables(LocalDate from, LocalDate to) {

        LocalDate today = LocalDate.now();

        List<OpenInvoiceView> open = reportRepository.openInvoices(
                List.of(InvoiceStatus.UNPAID, InvoiceStatus.PARTIAL), from, to);

        long[] bucketCounts = new long[AGING_LABELS.length];
        BigDecimal[] bucketAmounts = new BigDecimal[AGING_LABELS.length];
        java.util.Arrays.fill(bucketAmounts, ZERO);

        Map<Long, CustomerAcc> customers = new LinkedHashMap<>();

        BigDecimal totalOutstanding = ZERO;
        BigDecimal overdueAmount = ZERO;
        long invoiceCount = 0;
        long overdueCount = 0;

        for (OpenInvoiceView invoice : open) {

            BigDecimal outstanding = money(invoice.getTotal()).subtract(money(invoice.getAmountPaid()));

            if (outstanding.signum() <= 0) {
                continue;
            }

            long daysOverdue = ChronoUnit.DAYS.between(invoice.getDueDate(), today);
            boolean overdue = daysOverdue > 0;
            int bucket = bucketIndex(daysOverdue);

            invoiceCount++;
            totalOutstanding = totalOutstanding.add(outstanding);
            bucketCounts[bucket]++;
            bucketAmounts[bucket] = bucketAmounts[bucket].add(outstanding);

            if (overdue) {
                overdueCount++;
                overdueAmount = overdueAmount.add(outstanding);
            }

            CustomerAcc acc = customers.computeIfAbsent(
                    invoice.getCustomerId(), id -> new CustomerAcc(id, invoice.getCustomerName()));
            acc.invoices++;
            acc.outstanding = acc.outstanding.add(outstanding);
            if (overdue) {
                acc.overdue = acc.overdue.add(outstanding);
            }
        }

        List<AgingBucket> aging = new ArrayList<>();
        for (int i = 0; i < AGING_LABELS.length; i++) {
            aging.add(new AgingBucket(AGING_LABELS[i], bucketCounts[i], bucketAmounts[i]));
        }

        List<CustomerReceivable> byCustomer = customers.values().stream()
                .sorted(Comparator.comparing((CustomerAcc c) -> c.outstanding).reversed())
                .map(c -> new CustomerReceivable(c.id, c.name, c.invoices, c.outstanding, c.overdue))
                .toList();

        return new Receivables(today, from, to, totalOutstanding, invoiceCount,
                overdueAmount, overdueCount, aging, byCustomer);
    }

    private int bucketIndex(long daysOverdue) {
        if (daysOverdue <= 0) {
            return 0;
        }
        if (daysOverdue <= 30) {
            return 1;
        }
        if (daysOverdue <= 60) {
            return 2;
        }
        if (daysOverdue <= 90) {
            return 3;
        }
        return 4;
    }

    private static final class CustomerAcc {
        final Long id;
        final String name;
        long invoices;
        BigDecimal outstanding = ZERO;
        BigDecimal overdue = ZERO;

        CustomerAcc(Long id, String name) {
            this.id = id;
            this.name = name;
        }
    }

    @Override
    public List<InventoryResponse> getLowStock() {
        return inventoryService.getLowStock();
    }

    @Override
    public Dashboard getDashboard() {

        LocalDate today = LocalDate.now();
        LocalDate monthStart = today.withDayOfMonth(1);

        SalesTotalsView todaySales = reportRepository.salesTotals(SaleStatus.CONFIRMED, today, today);
        ProfitLoss month = getProfitLoss(monthStart, today);
        Receivables receivables = getReceivables(null, null);
        TotalsView openOrders = reportRepository.openPurchases(PurchaseStatus.ORDERED);

        // Last 7 days including today, with zeros for days without sales
        LocalDate trendStart = today.minusDays(6);
        Map<LocalDate, SalesDayView> byDay = new LinkedHashMap<>();
        for (SalesDayView row : reportRepository.salesByDay(SaleStatus.CONFIRMED, trendStart, today)) {
            byDay.put(row.getPeriodDate(), row);
        }

        List<DailyRevenue> trend = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            LocalDate day = trendStart.plusDays(i);
            SalesDayView row = byDay.get(day);
            trend.add(new DailyRevenue(day,
                    row == null ? 0 : count(row.getOrders()),
                    row == null ? ZERO : money(row.getSubtotal())));
        }

        List<TopProduct> top = toTopProducts(
                reportRepository.topProducts(SaleStatus.CONFIRMED, monthStart, today, PageRequest.of(0, 5)));

        return new Dashboard(today,
                count(todaySales.getOrders()), money(todaySales.getSubtotal()),
                month.revenue(), month.grossProfit(), month.operatingExpenses(), month.netProfit(),
                receivables.totalOutstanding(), receivables.overdueAmount(),
                inventoryService.getLowStock().size(),
                money(reportRepository.stockValueAtCost()),
                count(openOrders.getEntries()), money(openOrders.getTotal()),
                trend, top);
    }

    private String periodKey(LocalDate date, ReportGroupBy groupBy) {
        return (groupBy == ReportGroupBy.MONTH) ? YearMonth.from(date).toString() : date.toString();
    }

    private long count(Long value) {
        return (value == null) ? 0 : value;
    }

    private BigDecimal money(BigDecimal value) {
        return (value == null) ? ZERO : value.setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal percent(BigDecimal part, BigDecimal whole) {
        if (whole.signum() == 0) {
            return ZERO;
        }
        return part.multiply(HUNDRED).divide(whole, 2, RoundingMode.HALF_UP);
    }
}