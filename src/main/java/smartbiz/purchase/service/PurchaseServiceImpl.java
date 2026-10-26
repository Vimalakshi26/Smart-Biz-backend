package smartbiz.purchase.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import smartbiz.inventory.entity.MovementType;
import smartbiz.inventory.service.InventoryService;
import smartbiz.product.entity.Product;
import smartbiz.product.exception.ProductNotFoundException;
import smartbiz.product.repository.ProductRepository;
import smartbiz.purchase.dto.PurchaseItemRequest;
import smartbiz.purchase.dto.PurchaseRequest;
import smartbiz.purchase.dto.PurchaseResponse;
import smartbiz.purchase.dto.PurchaseSummaryResponse;
import smartbiz.purchase.entity.PurchaseItem;
import smartbiz.purchase.entity.PurchaseOrder;
import smartbiz.purchase.entity.PurchaseStatus;
import smartbiz.purchase.exception.InvalidPurchaseStateException;
import smartbiz.purchase.exception.PurchaseNotFoundException;
import smartbiz.purchase.repository.PurchaseOrderRepository;
import smartbiz.supplier.entity.Supplier;
import smartbiz.supplier.exception.SupplierNotFoundException;
import smartbiz.supplier.repository.SupplierRepository;

@Service
@Transactional
public class PurchaseServiceImpl implements PurchaseService {

    private final PurchaseOrderRepository purchaseRepository;
    private final SupplierRepository supplierRepository;
    private final ProductRepository productRepository;
    private final InventoryService inventoryService;

    public PurchaseServiceImpl(PurchaseOrderRepository purchaseRepository,
                               SupplierRepository supplierRepository,
                               ProductRepository productRepository,
                               InventoryService inventoryService) {
        this.purchaseRepository = purchaseRepository;
        this.supplierRepository = supplierRepository;
        this.productRepository = productRepository;
        this.inventoryService = inventoryService;
    }

    @Override
    public PurchaseResponse createPurchase(PurchaseRequest request) {

        Supplier supplier = supplierRepository.findById(request.getSupplierId())
                .orElseThrow(() -> new SupplierNotFoundException(request.getSupplierId()));

        if (!supplier.isActive()) {
            throw new IllegalArgumentException("Supplier is inactive");
        }

        PurchaseStatus status = (request.getStatus() == null)
                ? PurchaseStatus.DRAFT
                : request.getStatus();

        if (status != PurchaseStatus.DRAFT && status != PurchaseStatus.ORDERED) {
            throw new IllegalArgumentException("A new purchase can only be DRAFT or ORDERED");
        }

        List<Long> productIds = request.getItems().stream()
                .map(PurchaseItemRequest::getProductId)
                .toList();

        if (productIds.stream().distinct().count() != productIds.size()) {
            throw new IllegalArgumentException("Each product can appear only once in a purchase");
        }

        Map<Long, Product> products = productRepository.findAllById(productIds).stream()
                .collect(Collectors.toMap(Product::getId, Function.identity()));

        PurchaseOrder po = new PurchaseOrder();
        po.setSupplier(supplier);
        po.setStatus(status);
        po.setOrderDate(request.getOrderDate() == null ? LocalDate.now() : request.getOrderDate());

        BigDecimal total = BigDecimal.ZERO;

        for (PurchaseItemRequest itemRequest : request.getItems()) {

            Product product = products.get(itemRequest.getProductId());

            if (product == null) {
                throw new ProductNotFoundException(itemRequest.getProductId());
            }

            if (!product.isActive()) {
                throw new IllegalArgumentException(
                        "Product '" + product.getSku() + "' is inactive");
            }

            PurchaseItem item = new PurchaseItem(
                    product, itemRequest.getQuantity(), itemRequest.getUnitCost());

            po.addItem(item);
            total = total.add(item.getLineTotal());
        }

        po.setTotal(total.setScale(2, RoundingMode.HALF_UP));

        PurchaseOrder saved = purchaseRepository.save(po);

        // The id exists now (IDENTITY), so the number is unique and race-free
        saved.setPoNumber(String.format("PO-%d-%05d", LocalDate.now().getYear(), saved.getId()));

        return PurchaseResponse.fromEntity(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PurchaseSummaryResponse> getAllPurchases(int page, int size, PurchaseStatus status,
                                                         Long supplierId, String search,
                                                         String sortBy, String direction) {

        String term = (search == null || search.isBlank()) ? null : search.trim();

        Sort.Direction sortDirection = direction.equalsIgnoreCase("asc")
                ? Sort.Direction.ASC
                : Sort.Direction.DESC;

        PageRequest pageable = PageRequest.of(page, size, Sort.by(sortDirection, sortBy));

        return purchaseRepository.search(status, supplierId, term, pageable)
                .map(PurchaseSummaryResponse::fromEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public PurchaseResponse getPurchaseById(Long id) {

        PurchaseOrder po = purchaseRepository.findDetailById(id)
                .orElseThrow(() -> new PurchaseNotFoundException(id));

        return PurchaseResponse.fromEntity(po);
    }

    @Override
    public PurchaseResponse markOrdered(Long id) {

        PurchaseOrder po = lockOrThrow(id);

        if (po.getStatus() != PurchaseStatus.DRAFT) {
            throw new InvalidPurchaseStateException(
                    "Only DRAFT purchases can be ordered (current status: " + po.getStatus() + ")");
        }

        po.setStatus(PurchaseStatus.ORDERED);

        return PurchaseResponse.fromEntity(po);
    }

    @Override
    public PurchaseResponse receivePurchase(Long id) {

        PurchaseOrder po = lockOrThrow(id);

        if (po.getStatus() != PurchaseStatus.ORDERED) {
            throw new InvalidPurchaseStateException(
                    "Only ORDERED purchases can be received (current status: " + po.getStatus() + ")");
        }

        List<PurchaseItem> items = new ArrayList<>(po.getItems());
        items.sort(Comparator.comparing(item -> item.getProduct().getId()));

        for (PurchaseItem item : items) {
            inventoryService.recordMovement(
                    item.getProduct().getId(),
                    MovementType.IN,
                    item.getQuantity(),
                    "PURCHASE",
                    po.getId(),
                    "Received " + po.getPoNumber());
        }

        po.setStatus(PurchaseStatus.RECEIVED);
        po.setReceivedAt(LocalDateTime.now());

        return PurchaseResponse.fromEntity(po);
    }

    @Override
    public PurchaseResponse cancelPurchase(Long id) {

        PurchaseOrder po = lockOrThrow(id);

        if (po.getStatus() != PurchaseStatus.DRAFT && po.getStatus() != PurchaseStatus.ORDERED) {
            throw new InvalidPurchaseStateException(
                    "Only DRAFT or ORDERED purchases can be cancelled (current status: "
                            + po.getStatus() + ")");
        }

        po.setStatus(PurchaseStatus.CANCELLED);

        return PurchaseResponse.fromEntity(po);
    }

    private PurchaseOrder lockOrThrow(Long id) {
        return purchaseRepository.findForUpdate(id)
                .orElseThrow(() -> new PurchaseNotFoundException(id));
    }
}