package smartbiz.invoice.service;

import java.time.LocalDate;

import org.springframework.data.domain.Page;

import smartbiz.invoice.dto.InvoiceResponse;
import smartbiz.invoice.dto.InvoiceSummaryResponse;
import smartbiz.invoice.entity.InvoiceStatus;

public interface InvoiceService {

    InvoiceResponse createFromSale(Long saleId, LocalDate dueDate);

    Page<InvoiceSummaryResponse> getAllInvoices(int page, int size, InvoiceStatus status,
                                                Long customerId, LocalDate fromDate, LocalDate toDate,
                                                String search, String sortBy, String direction);

    InvoiceResponse getInvoiceById(Long id);

    InvoiceResponse cancelInvoice(Long id);
}