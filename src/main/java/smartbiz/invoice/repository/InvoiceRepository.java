package smartbiz.invoice.repository;

import java.time.LocalDate;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;
import smartbiz.invoice.entity.Invoice;
import smartbiz.invoice.entity.InvoiceStatus;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

    boolean existsBySalesOrderId(Long salesOrderId);

    boolean existsBySalesOrderIdAndStatusNot(Long salesOrderId, InvoiceStatus status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select i from Invoice i where i.id = :id")
    Optional<Invoice> findForUpdate(@Param("id") Long id);

    @Query("""
            select i from Invoice i
            join fetch i.salesOrder
            join fetch i.customer
            left join fetch i.items
            where i.id = :id
            """)
    Optional<Invoice> findDetailById(@Param("id") Long id);

    @Query(value = """
            select i from Invoice i
            join fetch i.salesOrder
            join fetch i.customer c
            where (:status is null or i.status = :status)
              and (:customerId is null or c.id = :customerId)
              and (:fromDate is null or i.issueDate >= :fromDate)
              and (:toDate is null or i.issueDate <= :toDate)
              and (:search is null
                   or lower(i.invoiceNumber) like lower(concat('%', :search, '%'))
                   or lower(i.customerName) like lower(concat('%', :search, '%')))
            """,
           countQuery = """
            select count(i) from Invoice i
            where (:status is null or i.status = :status)
              and (:customerId is null or i.customer.id = :customerId)
              and (:fromDate is null or i.issueDate >= :fromDate)
              and (:toDate is null or i.issueDate <= :toDate)
              and (:search is null
                   or lower(i.invoiceNumber) like lower(concat('%', :search, '%'))
                   or lower(i.customerName) like lower(concat('%', :search, '%')))
            """)
    Page<Invoice> search(@Param("status") InvoiceStatus status,
                         @Param("customerId") Long customerId,
                         @Param("fromDate") LocalDate fromDate,
                         @Param("toDate") LocalDate toDate,
                         @Param("search") String search,
                         Pageable pageable);
}