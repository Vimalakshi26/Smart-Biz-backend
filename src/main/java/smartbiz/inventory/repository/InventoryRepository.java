package smartbiz.inventory.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;
import smartbiz.inventory.entity.Inventory;

public interface InventoryRepository extends JpaRepository<Inventory, Long> {

    @Modifying
    @Query(value = "INSERT IGNORE INTO inventory (product_id, quantity_on_hand, updated_at) "
                 + "VALUES (:productId, 0, NOW())", nativeQuery = true)
    void insertIfAbsent(@Param("productId") Long productId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select i from Inventory i where i.productId = :productId")
    Optional<Inventory> findForUpdate(@Param("productId") Long productId);

    @Query(value = """
            select p.id as productId, p.sku as sku, p.name as name,
                   coalesce(i.quantityOnHand, 0) as quantityOnHand,
                   p.reorderLevel as reorderLevel
            from Product p left join Inventory i on i.productId = p.id
            where p.active = true
              and (:search is null
                   or lower(p.name) like lower(concat('%', :search, '%'))
                   or lower(p.sku)  like lower(concat('%', :search, '%')))
            order by p.name
            """,
           countQuery = """
            select count(p) from Product p
            where p.active = true
              and (:search is null
                   or lower(p.name) like lower(concat('%', :search, '%'))
                   or lower(p.sku)  like lower(concat('%', :search, '%')))
            """)
    Page<InventoryView> search(@Param("search") String search, Pageable pageable);

    @Query("""
            select p.id as productId, p.sku as sku, p.name as name,
                   coalesce(i.quantityOnHand, 0) as quantityOnHand,
                   p.reorderLevel as reorderLevel
            from Product p left join Inventory i on i.productId = p.id
            where p.active = true
              and coalesce(i.quantityOnHand, 0) <= p.reorderLevel
            order by coalesce(i.quantityOnHand, 0), p.name
            """)
    List<InventoryView> findLowStock();
}