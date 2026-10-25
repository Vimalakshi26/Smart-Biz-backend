package smartbiz.supplier.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import smartbiz.supplier.entity.Supplier;

public interface SupplierRepository extends JpaRepository<Supplier, Long> {

    boolean existsByPhone(String phone);

    boolean existsByPhoneAndIdNot(String phone, Long id);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    @Query("""
            select s from Supplier s
            where (:includeInactive = true or s.active = true)
              and (:search is null
                   or lower(s.name) like lower(concat('%', :search, '%'))
                   or lower(s.contactPerson) like lower(concat('%', :search, '%'))
                   or lower(s.email) like lower(concat('%', :search, '%'))
                   or s.phone like concat('%', :search, '%'))
            """)
    Page<Supplier> search(@Param("search") String search,
                          @Param("includeInactive") boolean includeInactive,
                          Pageable pageable);
}