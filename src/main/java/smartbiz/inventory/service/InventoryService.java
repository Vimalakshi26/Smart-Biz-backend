package smartbiz.inventory.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import smartbiz.inventory.dto.AdjustStockRequest;
import smartbiz.inventory.dto.InventoryResponse;
import smartbiz.inventory.dto.StockMovementResponse;
import smartbiz.inventory.entity.MovementType;

public interface InventoryService {

    Page<InventoryResponse> getInventory(String search, Pageable pageable);

    List<InventoryResponse> getLowStock();

    Page<StockMovementResponse> getMovements(Long productId, Pageable pageable);

    StockMovementResponse adjustStock(AdjustStockRequest request);

    StockMovementResponse recordMovement(Long productId, MovementType type, int quantity,
                                         String referenceType, Long referenceId, String note);
}