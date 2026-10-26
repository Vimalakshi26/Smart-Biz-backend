package smartbiz.sales.repository;

import java.time.LocalDate;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;
import smartbiz.sales.entity.SaleStatus;
import smartbiz.sales.entity.SalesOrder;

public interface SalesOrderRepository extends JpaRepository<SalesOrder, Long> {

    /** Locks the row so two cancel calls on the same sale cannot interleave. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select so from SalesOrder so where so.id = :id")
    Optional<SalesOrder> findForUpdate(@Param("id") Long id);

    @Query("""
            select so from SalesOrder so
            join fetch so.customer
            left join fetch so.items i
            left join fetch i.product
            where so.id = :id
            """)
    Optional<SalesOrder> findDetailById(@Param("id") Long id);

    @Query(value = """
            select so from SalesOrder so
            join fetch so.customer c
            where (:status is null or so.status = :status)
              and (:customerId is null or c.id = :customerId)
              and (:fromDate is null or so.orderDate >= :fromDate)
              and (:toDate is null or so.orderDate <= :toDate)
              and (:search is null
                   or lower(so.orderNumber) like lower(concat('%', :search, '%'))
                   or lower(c.name) like lower(concat('%', :search, '%')))
            """,
           countQuery = """
            select count(so) from SalesOrder so
            join so.customer c
            where (:status is null or so.status = :status)
              and (:customerId is null or c.id = :customerId)
              and (:fromDate is null or so.orderDate >= :fromDate)
              and (:toDate is null or so.orderDate <= :toDate)
              and (:search is null
                   or lower(so.orderNumber) like lower(concat('%', :search, '%'))
                   or lower(c.name) like lower(concat('%', :search, '%')))
            """)
    Page<SalesOrder> search(@Param("status") SaleStatus status,
                            @Param("customerId") Long customerId,
                            @Param("fromDate") LocalDate fromDate,
                            @Param("toDate") LocalDate toDate,
                            @Param("search") String search,
                            Pageable pageable);
}