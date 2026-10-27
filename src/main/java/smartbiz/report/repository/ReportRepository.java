package smartbiz.report.repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import smartbiz.invoice.entity.InvoiceStatus;
import smartbiz.payment.entity.PaymentMethod;
import smartbiz.purchase.entity.PurchaseStatus;
import smartbiz.sales.entity.SaleStatus;
import smartbiz.sales.entity.SalesOrder;

public interface ReportRepository extends Repository<SalesOrder, Long> {

    interface SalesTotalsView {
        Long getOrders();
        BigDecimal getSubtotal();
        BigDecimal getTax();
        BigDecimal getTotal();
    }

    interface SalesDayView {
        LocalDate getPeriodDate();
        Long getOrders();
        BigDecimal getSubtotal();
        BigDecimal getTax();
        BigDecimal getTotal();
    }

    interface SalesItemTotalsView {
        Long getUnits();
        BigDecimal getCogs();
    }

    interface TopProductView {
        Long getProductId();
        String getSku();
        String getName();
        Long getQuantitySold();
        BigDecimal getRevenue();
    }

    interface PurchaseStatusView {
        PurchaseStatus getStatus();
        Long getOrders();
        BigDecimal getTotal();
    }

    interface SupplierTotalView {
        Long getSupplierId();
        String getName();
        Long getOrders();
        BigDecimal getTotal();
    }

    interface TotalsView {
        Long getEntries();
        BigDecimal getTotal();
    }

    interface ExpenseCategoryView {
        Long getCategoryId();
        String getName();
        Long getEntries();
        BigDecimal getTotal();
    }

    interface ExpenseMethodView {
        PaymentMethod getMethod();
        Long getEntries();
        BigDecimal getTotal();
    }

    interface ExpenseDayView {
        LocalDate getPeriodDate();
        Long getEntries();
        BigDecimal getTotal();
    }

    interface OpenInvoiceView {
        Long getCustomerId();
        String getCustomerName();
        LocalDate getDueDate();
        BigDecimal getTotal();
        BigDecimal getAmountPaid();
    }

    @Query("""
            select count(so) as orders, sum(so.subtotal) as subtotal,
                   sum(so.tax) as tax, sum(so.total) as total
            from SalesOrder so
            where so.status = :status
              and so.orderDate between :rangeStart and :rangeEnd
            """)
    SalesTotalsView salesTotals(@Param("status") SaleStatus status,
                                @Param("rangeStart") LocalDate rangeStart,
                                @Param("rangeEnd") LocalDate rangeEnd);

    @Query("""
            select count(so) from SalesOrder so
            where so.status = :status
              and so.orderDate between :rangeStart and :rangeEnd
            """)
    long countSales(@Param("status") SaleStatus status,
                    @Param("rangeStart") LocalDate rangeStart,
                    @Param("rangeEnd") LocalDate rangeEnd);

    @Query("""
            select so.orderDate as periodDate, count(so) as orders,
                   sum(so.subtotal) as subtotal, sum(so.tax) as tax, sum(so.total) as total
            from SalesOrder so
            where so.status = :status
              and so.orderDate between :rangeStart and :rangeEnd
            group by so.orderDate
            order by so.orderDate
            """)
    List<SalesDayView> salesByDay(@Param("status") SaleStatus status,
                                  @Param("rangeStart") LocalDate rangeStart,
                                  @Param("rangeEnd") LocalDate rangeEnd);

    @Query("""
            select sum(i.quantity) as units, sum(i.quantity * i.costPrice) as cogs
            from SalesItem i join i.salesOrder so
            where so.status = :status
              and so.orderDate between :rangeStart and :rangeEnd
            """)
    SalesItemTotalsView salesItemTotals(@Param("status") SaleStatus status,
                                        @Param("rangeStart") LocalDate rangeStart,
                                        @Param("rangeEnd") LocalDate rangeEnd);

    @Query("""
            select p.id as productId, p.sku as sku, p.name as name,
                   sum(i.quantity) as quantitySold,
                   sum(i.quantity * i.unitPrice) as revenue
            from SalesItem i join i.salesOrder so join i.product p
            where so.status = :status
              and so.orderDate between :rangeStart and :rangeEnd
            group by p.id, p.sku, p.name
            order by sum(i.quantity * i.unitPrice) desc
            """)
    List<TopProductView> topProducts(@Param("status") SaleStatus status,
                                     @Param("rangeStart") LocalDate rangeStart,
                                     @Param("rangeEnd") LocalDate rangeEnd,
                                     Pageable pageable);

    @Query("""
            select po.status as status, count(po) as orders, sum(po.total) as total
            from PurchaseOrder po
            where po.orderDate between :rangeStart and :rangeEnd
            group by po.status
            """)
    List<PurchaseStatusView> purchaseTotalsByStatus(@Param("rangeStart") LocalDate rangeStart,
                                                    @Param("rangeEnd") LocalDate rangeEnd);

    @Query("""
            select s.id as supplierId, s.name as name, count(po) as orders, sum(po.total) as total
            from PurchaseOrder po join po.supplier s
            where po.status = :status
              and po.orderDate between :rangeStart and :rangeEnd
            group by s.id, s.name
            order by sum(po.total) desc
            """)
    List<SupplierTotalView> topSuppliers(@Param("status") PurchaseStatus status,
                                         @Param("rangeStart") LocalDate rangeStart,
                                         @Param("rangeEnd") LocalDate rangeEnd,
                                         Pageable pageable);

    @Query("""
            select count(po) as entries, sum(po.total) as total
            from PurchaseOrder po
            where po.status = :status
            """)
    TotalsView openPurchases(@Param("status") PurchaseStatus status);

    @Query("""
            select count(e) as entries, sum(e.amount) as total
            from Expense e
            where e.expenseDate between :rangeStart and :rangeEnd
            """)
    TotalsView expenseTotals(@Param("rangeStart") LocalDate rangeStart,
                             @Param("rangeEnd") LocalDate rangeEnd);

    @Query("""
            select c.id as categoryId, c.name as name, count(e) as entries, sum(e.amount) as total
            from Expense e join e.category c
            where e.expenseDate between :rangeStart and :rangeEnd
            group by c.id, c.name
            order by sum(e.amount) desc
            """)
    List<ExpenseCategoryView> expenseByCategory(@Param("rangeStart") LocalDate rangeStart,
                                                @Param("rangeEnd") LocalDate rangeEnd);

    @Query("""
            select e.paymentMethod as method, count(e) as entries, sum(e.amount) as total
            from Expense e
            where e.expenseDate between :rangeStart and :rangeEnd
            group by e.paymentMethod
            order by sum(e.amount) desc
            """)
    List<ExpenseMethodView> expenseByMethod(@Param("rangeStart") LocalDate rangeStart,
                                            @Param("rangeEnd") LocalDate rangeEnd);

    @Query("""
            select e.expenseDate as periodDate, count(e) as entries, sum(e.amount) as total
            from Expense e
            where e.expenseDate between :rangeStart and :rangeEnd
            group by e.expenseDate
            order by e.expenseDate
            """)
    List<ExpenseDayView> expenseByDay(@Param("rangeStart") LocalDate rangeStart,
                                      @Param("rangeEnd") LocalDate rangeEnd);

    @Query("""
            select sum(p.amount) from Payment p
            where p.paidAt >= :paidFrom and p.paidAt < :paidBefore
            """)
    BigDecimal paymentsReceived(@Param("paidFrom") LocalDateTime paidFrom,
                                @Param("paidBefore") LocalDateTime paidBefore);

    @Query("""
            select i.customer.id as customerId, i.customerName as customerName,
                   i.dueDate as dueDate, i.total as total, i.amountPaid as amountPaid
            from Invoice i
            where i.status in :statuses
              and (:rangeStart is null or i.issueDate >= :rangeStart)
              and (:rangeEnd is null or i.issueDate <= :rangeEnd)
            """)
    List<OpenInvoiceView> openInvoices(@Param("statuses") Collection<InvoiceStatus> statuses,
                                       @Param("rangeStart") LocalDate rangeStart,
                                       @Param("rangeEnd") LocalDate rangeEnd);

    @Query("""
            select sum(inv.quantityOnHand * p.costPrice)
            from Inventory inv, Product p
            where p.id = inv.productId and p.active = true
            """)
    BigDecimal stockValueAtCost();
}