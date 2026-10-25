package smartbiz.inventory.dto;

import java.time.LocalDateTime;

import smartbiz.inventory.entity.MovementType;
import smartbiz.inventory.entity.StockMovement;

public class StockMovementResponse {

    private Long id;
    private Long productId;
    private MovementType type;
    private Integer quantity;
    private Integer quantityAfter;
    private String referenceType;
    private Long referenceId;
    private String note;
    private LocalDateTime createdAt;

    public StockMovementResponse() {
    }

    public static StockMovementResponse fromEntity(StockMovement movement) {
        StockMovementResponse response = new StockMovementResponse();

        response.setId(movement.getId());
        response.setProductId(movement.getProductId());
        response.setType(movement.getType());
        response.setQuantity(movement.getQuantity());
        response.setQuantityAfter(movement.getQuantityAfter());
        response.setReferenceType(movement.getReferenceType());
        response.setReferenceId(movement.getReferenceId());
        response.setNote(movement.getNote());
        response.setCreatedAt(movement.getCreatedAt());

        return response;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public MovementType getType() {
        return type;
    }

    public void setType(MovementType type) {
        this.type = type;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public Integer getQuantityAfter() {
        return quantityAfter;
    }

    public void setQuantityAfter(Integer quantityAfter) {
        this.quantityAfter = quantityAfter;
    }

    public String getReferenceType() {
        return referenceType;
    }

    public void setReferenceType(String referenceType) {
        this.referenceType = referenceType;
    }

    public Long getReferenceId() {
        return referenceId;
    }

    public void setReferenceId(Long referenceId) {
        this.referenceId = referenceId;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}