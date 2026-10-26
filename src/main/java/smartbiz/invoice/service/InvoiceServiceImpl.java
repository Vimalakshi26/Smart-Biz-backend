package smartbiz.invoice.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import smartbiz.customer.entity.Customer;
import smartbiz.invoice.dto.InvoiceResponse;
import smartbiz.invoice.dto.InvoiceSummaryResponse;
import smartbiz.invoice.entity.Invoice;
import smartbiz.invoice.entity.InvoiceItem;
import smartbiz.invoice.entity.InvoiceSequence;
import smartbiz.invoice.entity.InvoiceStatus;
import smartbiz.invoice.exception.DuplicateInvoiceException;
import smartbiz.invoice.exception.InvalidInvoiceStateException;
import smartbiz.invoice.exception.InvoiceNotFoundException;
import smartbiz.invoice.repository.InvoiceRepository;
import smartbiz.invoice.repository.InvoiceSequenceRepository;
import smartbiz.sales.entity.SaleStatus;
import smartbiz.sales.entity.SalesItem;
import smartbiz.sales.entity.SalesOrder;
import smartbiz.sales.exception.SaleNotFoundException;
import smartbiz.sales.repository.SalesOrderRepository;

@Service
@Transactional
public class InvoiceServiceImpl implements InvoiceService {

    private static final int DEFAULT_DUE_DAYS = 15;

    private final InvoiceRepository invoiceRepository;
    private final InvoiceSequenceRepository sequenceRepository;
    private final SalesOrderRepository salesRepository;

    public InvoiceServiceImpl(InvoiceRepository invoiceRepository,
                              InvoiceSequenceRepository sequenceRepository,
                              SalesOrderRepository salesRepository) {
        this.invoiceRepository = invoiceRepository;
        this.sequenceRepository = sequenceRepository;
        this.salesRepository = salesRepository;
    }

    @Override
    public InvoiceResponse createFromSale(Long saleId, LocalDate dueDate) {

        SalesOrder sale = salesRepository.findForUpdate(saleId)
                .orElseThrow(() -> new SaleNotFoundException(saleId));

        if (sale.getStatus() != SaleStatus.CONFIRMED) {
            throw new InvalidInvoiceStateException(
                    "An invoice can only be created for a CONFIRMED sale (current status: "
                            + sale.getStatus() + ")");
        }

        if (invoiceRepository.existsBySalesOrderId(saleId)) {
            throw new DuplicateInvoiceException(saleId);
        }

        LocalDate issueDate = LocalDate.now();
        LocalDate due = (dueDate == null) ? issueDate.plusDays(DEFAULT_DUE_DAYS) : dueDate;

        if (due.isBefore(issueDate)) {
            throw new IllegalArgumentException("Due date cannot be before the issue date");
        }

        Customer customer = sale.getCustomer();

        Invoice invoice = new Invoice();
        invoice.setInvoiceNumber(nextInvoiceNumber(issueDate.getYear()));
        invoice.setSalesOrder(sale);
        invoice.setCustomer(customer);
        invoice.setCustomerName(customer.getName());
        invoice.setCustomerPhone(customer.getPhone());
        invoice.setCustomerEmail(customer.getEmail());
        invoice.setCustomerAddress(customer.getAddress());
        invoice.setIssueDate(issueDate);
        invoice.setDueDate(due);
        invoice.setSubtotal(sale.getSubtotal());
        invoice.setTax(sale.getTax());
        invoice.setTotal(sale.getTotal());
        invoice.setStatus(InvoiceStatus.UNPAID);

        List<SalesItem> saleItems = new ArrayList<>(sale.getItems());
        saleItems.sort(Comparator.comparing(SalesItem::getId));

        for (SalesItem saleItem : saleItems) {
            invoice.addItem(new InvoiceItem(
                    saleItem.getProduct().getSku(),
                    saleItem.getProduct().getName(),
                    saleItem.getQuantity(),
                    saleItem.getUnitPrice(),
                    saleItem.getTaxPercent(),
                    saleItem.getLineSubtotal(),
                    saleItem.getLineTax(),
                    saleItem.getLineTotal()));
        }

        return InvoiceResponse.fromEntity(invoiceRepository.save(invoice));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<InvoiceSummaryResponse> getAllInvoices(int page, int size, InvoiceStatus status,
                                                       Long customerId, LocalDate fromDate, LocalDate toDate,
                                                       String search, String sortBy, String direction) {

        String term = (search == null || search.isBlank()) ? null : search.trim();

        Sort.Direction sortDirection = direction.equalsIgnoreCase("asc")
                ? Sort.Direction.ASC
                : Sort.Direction.DESC;

        PageRequest pageable = PageRequest.of(page, size, Sort.by(sortDirection, sortBy));

        return invoiceRepository.search(status, customerId, fromDate, toDate, term, pageable)
                .map(InvoiceSummaryResponse::fromEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public InvoiceResponse getInvoiceById(Long id) {

        Invoice invoice = invoiceRepository.findDetailById(id)
                .orElseThrow(() -> new InvoiceNotFoundException(id));

        return InvoiceResponse.fromEntity(invoice);
    }

    @Override
    public InvoiceResponse cancelInvoice(Long id) {

        Invoice invoice = invoiceRepository.findForUpdate(id)
                .orElseThrow(() -> new InvoiceNotFoundException(id));

        if (invoice.getStatus() != InvoiceStatus.UNPAID) {
            throw new InvalidInvoiceStateException(
                    "Only UNPAID invoices can be cancelled (current status: " + invoice.getStatus() + ")");
        }

        invoice.setStatus(InvoiceStatus.CANCELLED);

        return InvoiceResponse.fromEntity(invoice);
    }

    private String nextInvoiceNumber(int year) {

        sequenceRepository.insertIfAbsent(year);

        InvoiceSequence sequence = sequenceRepository.findForUpdate(year)
                .orElseThrow(() -> new IllegalStateException("Invoice sequence missing for " + year));

        int next = sequence.getLastNumber() + 1;
        sequence.setLastNumber(next);

        return String.format("INV-%d-%04d", year, next);
    }
}