package smartbiz.inventory.dto;

import smartbiz.inventory.repository.InventoryView;

public class InventoryResponse {

    private Long productId;
    private String sku;
    private String name;
    private Integer quantityOnHand;
    private Integer reorderLevel;
    private boolean lowStock;

    public InventoryResponse() {
    }

    public static InventoryResponse fromView(InventoryView view) {
        InventoryResponse response = new InventoryResponse();

        int quantity = (view.getQuantityOnHand() == null) ? 0 : view.getQuantityOnHand();
        int reorder = (view.getReorderLevel() == null) ? 0 : view.getReorderLevel();

        response.setProductId(view.getProductId());
        response.setSku(view.getSku());
        response.setName(view.getName());
        response.setQuantityOnHand(quantity);
        response.setReorderLevel(reorder);
        response.setLowStock(quantity <= reorder);

        return response;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getQuantityOnHand() {
        return quantityOnHand;
    }

    public void setQuantityOnHand(Integer quantityOnHand) {
        this.quantityOnHand = quantityOnHand;
    }

    public Integer getReorderLevel() {
        return reorderLevel;
    }

    public void setReorderLevel(Integer reorderLevel) {
        this.reorderLevel = reorderLevel;
    }

    public boolean isLowStock() {
        return lowStock;
    }

    public void setLowStock(boolean lowStock) {
        this.lowStock = lowStock;
    }
}