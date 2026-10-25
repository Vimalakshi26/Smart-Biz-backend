package smartbiz.inventory.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class AdjustStockRequest {

    @NotNull(message = "Product id is required")
    private Long productId;

    @NotNull(message = "Quantity change is required")
    private Integer quantityChange;

    @NotBlank(message = "A reason note is required for adjustments")
    @Size(max = 255, message = "Note cannot exceed 255 characters")
    private String note;

    public AdjustStockRequest() {
    }

    public AdjustStockRequest(Long productId, Integer quantityChange, String note) {
        this.productId = productId;
        this.quantityChange = quantityChange;
        this.note = note;
    }

    @JsonIgnore
    @AssertTrue(message = "Quantity change cannot be zero")
    public boolean isQuantityChangeNonZero() {
        return quantityChange == null || quantityChange != 0;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public Integer getQuantityChange() {
        return quantityChange;
    }

    public void setQuantityChange(Integer quantityChange) {
        this.quantityChange = quantityChange;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}