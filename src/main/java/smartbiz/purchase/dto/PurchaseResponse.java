package smartbiz.purchase.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import smartbiz.purchase.entity.PurchaseOrder;
import smartbiz.purchase.entity.PurchaseStatus;

public class PurchaseResponse {

    private Long id;
    private String poNumber;
    private Long supplierId;
    private String supplierName;
    private PurchaseStatus status;
    private BigDecimal total;
    private LocalDate orderDate;
    private LocalDateTime receivedAt;
    private List<PurchaseItemResponse> items;

    public PurchaseResponse() {
    }

    public static PurchaseResponse fromEntity(PurchaseOrder po) {
        PurchaseResponse response = new PurchaseResponse();

        response.setId(po.getId());
        response.setPoNumber(po.getPoNumber());
        response.setSupplierId(po.getSupplier().getId());
        response.setSupplierName(po.getSupplier().getName());
        response.setStatus(po.getStatus());
        response.setTotal(po.getTotal());
        response.setOrderDate(po.getOrderDate());
        response.setReceivedAt(po.getReceivedAt());
        response.setItems(po.getItems().stream()
                .map(PurchaseItemResponse::fromEntity)
                .toList());

        return response;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getPoNumber() {
        return poNumber;
    }

    public void setPoNumber(String poNumber) {
        this.poNumber = poNumber;
    }

    public Long getSupplierId() {
        return supplierId;
    }

    public void setSupplierId(Long supplierId) {
        this.supplierId = supplierId;
    }

    public String getSupplierName() {
        return supplierName;
    }

    public void setSupplierName(String supplierName) {
        this.supplierName = supplierName;
    }

    public PurchaseStatus getStatus() {
        return status;
    }

    public void setStatus(PurchaseStatus status) {
        this.status = status;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    public LocalDate getOrderDate() {
        return orderDate;
    }

    public void setOrderDate(LocalDate orderDate) {
        this.orderDate = orderDate;
    }

    public LocalDateTime getReceivedAt() {
        return receivedAt;
    }

    public void setReceivedAt(LocalDateTime receivedAt) {
        this.receivedAt = receivedAt;
    }

    public List<PurchaseItemResponse> getItems() {
        return items;
    }

    public void setItems(List<PurchaseItemResponse> items) {
        this.items = items;
    }
}