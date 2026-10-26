package smartbiz.purchase.controller;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import smartbiz.purchase.dto.PurchaseRequest;
import smartbiz.purchase.dto.PurchaseResponse;
import smartbiz.purchase.dto.PurchaseSummaryResponse;
import smartbiz.purchase.entity.PurchaseStatus;
import smartbiz.purchase.service.PurchaseService;

@RestController
@RequestMapping("/api/purchases")
public class PurchaseController {

    private final PurchaseService purchaseService;

    public PurchaseController(PurchaseService purchaseService) {
        this.purchaseService = purchaseService;
    }

    @PostMapping
    public ResponseEntity<PurchaseResponse> createPurchase(
            @Valid @RequestBody PurchaseRequest request) {

        PurchaseResponse response = purchaseService.createPurchase(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<Page<PurchaseSummaryResponse>> getAllPurchases(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) PurchaseStatus status,
            @RequestParam(required = false) Long supplierId,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {

        if (page < 0) {
            throw new IllegalArgumentException("Page number cannot be negative");
        }

        if (size < 1 || size > 100) {
            throw new IllegalArgumentException("Page size must be between 1 and 100");
        }

        if (!sortBy.matches("id|poNumber|orderDate|total|status")) {
            throw new IllegalArgumentException("Invalid sort field");
        }

        if (!direction.equalsIgnoreCase("asc")
                && !direction.equalsIgnoreCase("desc")) {
            throw new IllegalArgumentException("Direction must be asc or desc");
        }

        return ResponseEntity.ok(
                purchaseService.getAllPurchases(
                        page, size, status, supplierId, search, sortBy, direction));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PurchaseResponse> getPurchaseById(
            @PathVariable Long id) {

        return ResponseEntity.ok(purchaseService.getPurchaseById(id));
    }

    @PostMapping("/{id}/order")
    public ResponseEntity<PurchaseResponse> markOrdered(
            @PathVariable Long id) {

        return ResponseEntity.ok(purchaseService.markOrdered(id));
    }

    @PostMapping("/{id}/receive")
    public ResponseEntity<PurchaseResponse> receivePurchase(
            @PathVariable Long id) {

        return ResponseEntity.ok(purchaseService.receivePurchase(id));
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<PurchaseResponse> cancelPurchase(
            @PathVariable Long id) {

        return ResponseEntity.ok(purchaseService.cancelPurchase(id));
    }
}