package smartbiz.sales.service;

import java.math.BigDecimal;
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

import smartbiz.customer.entity.Customer;
import smartbiz.customer.exception.CustomerNotFoundException;
import smartbiz.customer.repository.CustomerRepository;
import smartbiz.inventory.entity.MovementType;
import smartbiz.inventory.service.InventoryService;
import smartbiz.product.entity.Product;
import smartbiz.product.exception.ProductNotFoundException;
import smartbiz.product.repository.ProductRepository;
import smartbiz.sales.dto.SaleItemRequest;
import smartbiz.sales.dto.SaleRequest;
import smartbiz.sales.dto.SaleResponse;
import smartbiz.sales.dto.SaleSummaryResponse;
import smartbiz.sales.entity.SaleStatus;
import smartbiz.sales.entity.SalesItem;
import smartbiz.sales.entity.SalesOrder;
import smartbiz.sales.exception.InvalidSaleStateException;
import smartbiz.sales.exception.SaleNotFoundException;
import smartbiz.sales.repository.SalesOrderRepository;
import smartbiz.invoice.entity.InvoiceStatus;
import smartbiz.invoice.repository.InvoiceRepository;

@Service
@Transactional
public class SaleServiceImpl implements SaleService {

    private final SalesOrderRepository salesRepository;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;
    private final InventoryService inventoryService;
    private final InvoiceRepository invoiceRepository;

    public SaleServiceImpl(SalesOrderRepository salesRepository,
            CustomerRepository customerRepository,
            ProductRepository productRepository,
            InventoryService inventoryService,
            InvoiceRepository invoiceRepository) {
        this.salesRepository = salesRepository;
        this.customerRepository = customerRepository;
        this.productRepository = productRepository;
        this.inventoryService = inventoryService;
        this.invoiceRepository = invoiceRepository;

    }

    @Override
    public SaleResponse createSale(SaleRequest request) {

        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new CustomerNotFoundException(request.getCustomerId()));

        if (!customer.isActive()) {
            throw new IllegalArgumentException("Customer is inactive");
        }
        List<Long> productIds = request.getItems().stream()
                .map(SaleItemRequest::getProductId)
                .toList();

        if (productIds.stream().distinct().count() != productIds.size()) {
            throw new IllegalArgumentException("Each product can appear only once in a sale");
        }

        Map<Long, Product> products = productRepository.findAllById(productIds).stream()
                .collect(Collectors.toMap(Product::getId, Function.identity()));

        SalesOrder order = new SalesOrder();
        order.setCustomer(customer);
        order.setStatus(SaleStatus.CONFIRMED);
        order.setOrderDate(request.getOrderDate() == null ? LocalDate.now() : request.getOrderDate());

        BigDecimal subtotal = BigDecimal.ZERO;
        BigDecimal tax = BigDecimal.ZERO;

        for (SaleItemRequest itemRequest : request.getItems()) {

            Product product = products.get(itemRequest.getProductId());

            if (product == null) {
                throw new ProductNotFoundException(itemRequest.getProductId());
            }

            if (!product.isActive()) {
                throw new IllegalArgumentException(
                        "Product '" + product.getSku() + "' is inactive");
            }

            SalesItem item = new SalesItem(
                    product, itemRequest.getQuantity(), product.getPrice(),
                    product.getTaxPercent(), product.getCostPrice());
                    
            order.addItem(item);
            subtotal = subtotal.add(item.getLineSubtotal());
            tax = tax.add(item.getLineTax());
        }

        order.setSubtotal(subtotal);
        order.setTax(tax);
        order.setTotal(subtotal.add(tax));

        SalesOrder saved = salesRepository.save(order);

        // The id exists now (IDENTITY), so the number is unique and race-free
        saved.setOrderNumber(String.format("SO-%d-%05d", LocalDate.now().getYear(), saved.getId()));

        // Throws InsufficientStockException if any item is short: the whole sale rolls
        // back
        moveStock(saved, MovementType.OUT, "SALE", "Sale " + saved.getOrderNumber());

        return SaleResponse.fromEntity(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SaleSummaryResponse> getAllSales(int page, int size, SaleStatus status,
            Long customerId, LocalDate fromDate, LocalDate toDate,
            String search, String sortBy, String direction) {

        String term = (search == null || search.isBlank()) ? null : search.trim();

        Sort.Direction sortDirection = direction.equalsIgnoreCase("asc")
                ? Sort.Direction.ASC
                : Sort.Direction.DESC;

        PageRequest pageable = PageRequest.of(page, size, Sort.by(sortDirection, sortBy));

        return salesRepository.search(status, customerId, fromDate, toDate, term, pageable)
                .map(SaleSummaryResponse::fromEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public SaleResponse getSaleById(Long id) {

        SalesOrder order = salesRepository.findDetailById(id)
                .orElseThrow(() -> new SaleNotFoundException(id));

        return SaleResponse.fromEntity(order);
    }

    @Override
    public SaleResponse cancelSale(Long id) {

        SalesOrder order = salesRepository.findForUpdate(id)
                .orElseThrow(() -> new SaleNotFoundException(id));

        if (order.getStatus() != SaleStatus.CONFIRMED) {
            throw new InvalidSaleStateException(
                    "Only CONFIRMED sales can be cancelled (current status: " + order.getStatus() + ")");
        }

        if (invoiceRepository.existsBySalesOrderIdAndStatusNot(id, InvoiceStatus.CANCELLED)) {
            throw new InvalidSaleStateException(
                    "This sale has an active invoice. Cancel the invoice first.");
        }

        moveStock(order, MovementType.IN, "SALE_CANCEL", "Cancelled " + order.getOrderNumber());

        order.setStatus(SaleStatus.CANCELLED);
        order.setCancelledAt(LocalDateTime.now());

        return SaleResponse.fromEntity(order);
    }

    private void moveStock(SalesOrder order, MovementType type, String referenceType, String note) {

        List<SalesItem> items = new ArrayList<>(order.getItems());
        items.sort(Comparator.comparing(item -> item.getProduct().getId()));

        for (SalesItem item : items) {
            inventoryService.recordMovement(
                    item.getProduct().getId(),
                    type,
                    item.getQuantity(),
                    referenceType,
                    order.getId(),
                    note);
        }
    }
}