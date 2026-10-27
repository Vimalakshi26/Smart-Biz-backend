package smartbiz.payment.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import smartbiz.invoice.entity.Invoice;
import smartbiz.invoice.entity.InvoiceStatus;
import smartbiz.invoice.exception.InvalidInvoiceStateException;
import smartbiz.invoice.exception.InvoiceNotFoundException;
import smartbiz.invoice.repository.InvoiceRepository;
import smartbiz.payment.dto.PaymentRequest;
import smartbiz.payment.dto.PaymentResponse;
import smartbiz.payment.entity.Payment;
import smartbiz.payment.entity.PaymentMethod;
import smartbiz.payment.exception.PaymentExceedsBalanceException;
import smartbiz.payment.repository.PaymentRepository;

@Service
@Transactional
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final InvoiceRepository invoiceRepository;

    public PaymentServiceImpl(PaymentRepository paymentRepository,
                              InvoiceRepository invoiceRepository) {
        this.paymentRepository = paymentRepository;
        this.invoiceRepository = invoiceRepository;
    }

    @Override
    public PaymentResponse createPayment(PaymentRequest request) {

        Invoice invoice = invoiceRepository.findForUpdate(request.getInvoiceId())
                .orElseThrow(() -> new InvoiceNotFoundException(request.getInvoiceId()));

        if (invoice.getStatus() == InvoiceStatus.CANCELLED) {
            throw new InvalidInvoiceStateException(
                    "Cannot record a payment on a cancelled invoice");
        }

        if (invoice.getStatus() == InvoiceStatus.PAID) {
            throw new InvalidInvoiceStateException("Invoice is already fully paid");
        }

        BigDecimal amount = request.getAmount().setScale(2, RoundingMode.HALF_UP);
        BigDecimal balance = invoice.getBalance();

        if (amount.compareTo(balance) > 0) {
            throw new PaymentExceedsBalanceException(amount, balance);
        }

        LocalDateTime paidAt = (request.getPaidAt() == null)
                ? LocalDateTime.now()
                : request.getPaidAt();

        if (paidAt.toLocalDate().isBefore(invoice.getIssueDate())) {
            throw new IllegalArgumentException(
                    "Payment date cannot be before the invoice issue date (" + invoice.getIssueDate() + ")");
        }

        BigDecimal newAmountPaid = invoice.getAmountPaid().add(amount);

        invoice.setAmountPaid(newAmountPaid);
        invoice.setStatus(newAmountPaid.compareTo(invoice.getTotal()) == 0
                ? InvoiceStatus.PAID
                : InvoiceStatus.PARTIAL);

        Payment payment = new Payment(
                invoice,
                amount,
                request.getMethod(),
                blankToNull(request.getReference()),
                paidAt,
                invoice.getBalance());

        return PaymentResponse.fromEntity(paymentRepository.save(payment));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PaymentResponse> getAllPayments(int page, int size, PaymentMethod method,
                                                Long invoiceId, Long customerId,
                                                LocalDate fromDate, LocalDate toDate,
                                                String search, String sortBy, String direction) {

        String term = (search == null || search.isBlank()) ? null : search.trim();

        LocalDateTime from = (fromDate == null) ? null : fromDate.atStartOfDay();
        LocalDateTime to = (toDate == null) ? null : toDate.plusDays(1).atStartOfDay();

        Sort.Direction sortDirection = direction.equalsIgnoreCase("asc")
                ? Sort.Direction.ASC
                : Sort.Direction.DESC;

        PageRequest pageable = PageRequest.of(page, size, Sort.by(sortDirection, sortBy));

        return paymentRepository.search(method, invoiceId, customerId, from, to, term, pageable)
                .map(PaymentResponse::fromEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentResponse> getPaymentsForInvoice(Long invoiceId) {

        if (!invoiceRepository.existsById(invoiceId)) {
            throw new InvoiceNotFoundException(invoiceId);
        }

        return paymentRepository.findByInvoice(invoiceId).stream()
                .map(PaymentResponse::fromEntity)
                .toList();
    }

    private String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}