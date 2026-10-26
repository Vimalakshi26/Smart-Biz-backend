package smartbiz.invoice.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import smartbiz.invoice.entity.Invoice;
import smartbiz.invoice.entity.InvoiceStatus;

public class InvoiceSummaryResponse {

    private Long id;
    private String invoiceNumber;
    private Long salesOrderId;
    private Long customerId;
    private String customerName;
    private LocalDate issueDate;
    private LocalDate dueDate;
    private BigDecimal total;
    private BigDecimal amountPaid;
    private BigDecimal balance;
    private InvoiceStatus status;
    private boolean overdue;

    public InvoiceSummaryResponse() {
    }

    public static InvoiceSummaryResponse fromEntity(Invoice invoice) {
        InvoiceSummaryResponse response = new InvoiceSummaryResponse();

        response.setId(invoice.getId());
        response.setInvoiceNumber(invoice.getInvoiceNumber());
        response.setSalesOrderId(invoice.getSalesOrder().getId());
        response.setCustomerId(invoice.getCustomer().getId());
        response.setCustomerName(invoice.getCustomerName());
        response.setIssueDate(invoice.getIssueDate());
        response.setDueDate(invoice.getDueDate());
        response.setTotal(invoice.getTotal());
        response.setAmountPaid(invoice.getAmountPaid());
        response.setBalance(invoice.getBalance());
        response.setStatus(invoice.getStatus());
        response.setOverdue(InvoiceResponse.isOverdue(invoice));

        return response;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getInvoiceNumber() {
        return invoiceNumber;
    }

    public void setInvoiceNumber(String invoiceNumber) {
        this.invoiceNumber = invoiceNumber;
    }

    public Long getSalesOrderId() {
        return salesOrderId;
    }

    public void setSalesOrderId(Long salesOrderId) {
        this.salesOrderId = salesOrderId;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public LocalDate getIssueDate() {
        return issueDate;
    }

    public void setIssueDate(LocalDate issueDate) {
        this.issueDate = issueDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    public BigDecimal getAmountPaid() {
        return amountPaid;
    }

    public void setAmountPaid(BigDecimal amountPaid) {
        this.amountPaid = amountPaid;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public InvoiceStatus getStatus() {
        return status;
    }

    public void setStatus(InvoiceStatus status) {
        this.status = status;
    }

    public boolean isOverdue() {
        return overdue;
    }

    public void setOverdue(boolean overdue) {
        this.overdue = overdue;
    }
}