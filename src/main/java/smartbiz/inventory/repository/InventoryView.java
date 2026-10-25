package smartbiz.inventory.repository;

public interface InventoryView {

    Long getProductId();

    String getSku();

    String getName();

    Integer getQuantityOnHand();

    Integer getReorderLevel();
}