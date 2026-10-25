package smartbiz.inventory.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import smartbiz.inventory.dto.AdjustStockRequest;
import smartbiz.inventory.dto.InventoryResponse;
import smartbiz.inventory.dto.StockMovementResponse;
import smartbiz.inventory.entity.Inventory;
import smartbiz.inventory.entity.MovementType;
import smartbiz.inventory.entity.StockMovement;
import smartbiz.inventory.exception.InsufficientStockException;
import smartbiz.inventory.repository.InventoryRepository;
import smartbiz.inventory.repository.StockMovementRepository;
import smartbiz.product.exception.ProductNotFoundException;
import smartbiz.product.repository.ProductRepository;

@Service
@Transactional
public class InventoryServiceImpl implements InventoryService {

    private final InventoryRepository inventoryRepository;
    private final StockMovementRepository movementRepository;
    private final ProductRepository productRepository;

    public InventoryServiceImpl(InventoryRepository inventoryRepository,
                                StockMovementRepository movementRepository,
                                ProductRepository productRepository) {
        this.inventoryRepository = inventoryRepository;
        this.movementRepository = movementRepository;
        this.productRepository = productRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<InventoryResponse> getInventory(String search, Pageable pageable) {

        String term = (search == null || search.isBlank()) ? null : search.trim();

        return inventoryRepository.search(term, pageable)
                .map(InventoryResponse::fromView);
    }

    @Override
    @Transactional(readOnly = true)
    public List<InventoryResponse> getLowStock() {

        return inventoryRepository.findLowStock().stream()
                .map(InventoryResponse::fromView)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<StockMovementResponse> getMovements(Long productId, Pageable pageable) {

        if (!productRepository.existsById(productId)) {
            throw new ProductNotFoundException(productId);
        }

        return movementRepository
                .findByProductIdOrderByCreatedAtDescIdDesc(productId, pageable)
                .map(StockMovementResponse::fromEntity);
    }

    @Override
    public StockMovementResponse adjustStock(AdjustStockRequest request) {

        return recordMovement(
                request.getProductId(),
                MovementType.ADJUST,
                request.getQuantityChange(),
                "MANUAL",
                null,
                request.getNote().trim());
    }

    @Override
    public StockMovementResponse recordMovement(Long productId, MovementType type, int quantity,
                                                String referenceType, Long referenceId, String note) {

        if (type == MovementType.ADJUST) {
            if (quantity == 0) {
                throw new IllegalArgumentException("Quantity change cannot be zero");
            }
        } else if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }

        if (!productRepository.existsById(productId)) {
            throw new ProductNotFoundException(productId);
        }

        inventoryRepository.insertIfAbsent(productId);

        Inventory inventory = inventoryRepository.findForUpdate(productId)
                .orElseThrow(() -> new IllegalStateException(
                        "Inventory row missing for product " + productId));

        int delta = (type == MovementType.OUT) ? -quantity : quantity;
        int current = inventory.getQuantityOnHand();
        int updated = current + delta;

        if (updated < 0) {
            throw new InsufficientStockException(productId, current, Math.abs(delta));
        }

        inventory.setQuantityOnHand(updated);

        StockMovement movement = movementRepository.save(new StockMovement(
                productId, type, delta, updated, referenceType, referenceId, note));

        return StockMovementResponse.fromEntity(movement);
    }
}