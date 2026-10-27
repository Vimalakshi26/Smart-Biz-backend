package smartbiz.payment.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Page;

import smartbiz.payment.dto.PaymentRequest;
import smartbiz.payment.dto.PaymentResponse;
import smartbiz.payment.entity.PaymentMethod;

public interface PaymentService {

    PaymentResponse createPayment(PaymentRequest request);

    Page<PaymentResponse> getAllPayments(int page, int size, PaymentMethod method,
                                         Long invoiceId, Long customerId,
                                         LocalDate fromDate, LocalDate toDate,
                                         String search, String sortBy, String direction);

    List<PaymentResponse> getPaymentsForInvoice(Long invoiceId);
}