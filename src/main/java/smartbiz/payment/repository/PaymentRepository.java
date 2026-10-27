package smartbiz.payment.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import smartbiz.payment.entity.Payment;
import smartbiz.payment.entity.PaymentMethod;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    @Query("""
            select p from Payment p
            join fetch p.invoice
            where p.invoice.id = :invoiceId
            order by p.paidAt asc, p.id asc
            """)
    List<Payment> findByInvoice(@Param("invoiceId") Long invoiceId);

    @Query(value = """
            select p from Payment p
            join fetch p.invoice i
            where (:method is null or p.method = :method)
              and (:invoiceId is null or i.id = :invoiceId)
              and (:customerId is null or i.customer.id = :customerId)
              and (:from is null or p.paidAt >= :from)
              and (:to is null or p.paidAt < :to)
              and (:search is null
                   or lower(i.invoiceNumber) like lower(concat('%', :search, '%'))
                   or lower(i.customerName) like lower(concat('%', :search, '%'))
                   or lower(p.reference) like lower(concat('%', :search, '%')))
            """,
           countQuery = """
            select count(p) from Payment p
            join p.invoice i
            where (:method is null or p.method = :method)
              and (:invoiceId is null or i.id = :invoiceId)
              and (:customerId is null or i.customer.id = :customerId)
              and (:from is null or p.paidAt >= :from)
              and (:to is null or p.paidAt < :to)
              and (:search is null
                   or lower(i.invoiceNumber) like lower(concat('%', :search, '%'))
                   or lower(i.customerName) like lower(concat('%', :search, '%'))
                   or lower(p.reference) like lower(concat('%', :search, '%')))
            """)
    Page<Payment> search(@Param("method") PaymentMethod method,
                         @Param("invoiceId") Long invoiceId,
                         @Param("customerId") Long customerId,
                         @Param("from") LocalDateTime from,
                         @Param("to") LocalDateTime to,
                         @Param("search") String search,
                         Pageable pageable);
}