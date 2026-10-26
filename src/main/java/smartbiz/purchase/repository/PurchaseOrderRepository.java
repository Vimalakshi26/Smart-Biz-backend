package smartbiz.purchase.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;
import smartbiz.purchase.entity.PurchaseOrder;
import smartbiz.purchase.entity.PurchaseStatus;

public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select po from PurchaseOrder po where po.id = :id")
    Optional<PurchaseOrder> findForUpdate(@Param("id") Long id);

    @Query("""
            select po from PurchaseOrder po
            join fetch po.supplier
            left join fetch po.items i
            left join fetch i.product
            where po.id = :id
            """)
    Optional<PurchaseOrder> findDetailById(@Param("id") Long id);

    @Query(value = """
            select po from PurchaseOrder po
            join fetch po.supplier s
            where (:status is null or po.status = :status)
              and (:supplierId is null or s.id = :supplierId)
              and (:search is null
                   or lower(po.poNumber) like lower(concat('%', :search, '%'))
                   or lower(s.name) like lower(concat('%', :search, '%')))
            """,
           countQuery = """
            select count(po) from PurchaseOrder po
            join po.supplier s
            where (:status is null or po.status = :status)
              and (:supplierId is null or s.id = :supplierId)
              and (:search is null
                   or lower(po.poNumber) like lower(concat('%', :search, '%'))
                   or lower(s.name) like lower(concat('%', :search, '%')))
            """)
    Page<PurchaseOrder> search(@Param("status") PurchaseStatus status,
                               @Param("supplierId") Long supplierId,
                               @Param("search") String search,
                               Pageable pageable);
}