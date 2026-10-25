package smartbiz.inventory.controller;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import smartbiz.inventory.dto.AdjustStockRequest;
import smartbiz.inventory.dto.InventoryResponse;
import smartbiz.inventory.dto.StockMovementResponse;
import smartbiz.inventory.service.InventoryService;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @GetMapping
    public ResponseEntity<Page<InventoryResponse>> getInventory(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search) {

        validatePaging(page, size);

        return ResponseEntity.ok(
                inventoryService.getInventory(search, PageRequest.of(page, size)));
    }

    @GetMapping("/low-stock")
    public ResponseEntity<List<InventoryResponse>> getLowStock() {

        return ResponseEntity.ok(inventoryService.getLowStock());
    }

    @PostMapping("/adjust")
    public ResponseEntity<StockMovementResponse> adjustStock(
            @Valid @RequestBody AdjustStockRequest request) {

        StockMovementResponse response = inventoryService.adjustStock(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{productId}/movements")
    public ResponseEntity<Page<StockMovementResponse>> getMovements(
            @PathVariable Long productId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        validatePaging(page, size);

        return ResponseEntity.ok(
                inventoryService.getMovements(productId, PageRequest.of(page, size)));
    }

    private void validatePaging(int page, int size) {

        if (page < 0) {
            throw new IllegalArgumentException("Page number cannot be negative");
        }

        if (size < 1 || size > 100) {
            throw new IllegalArgumentException("Page size must be between 1 and 100");
        }
    }
}