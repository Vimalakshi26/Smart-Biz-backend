package smartbiz.customer.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import smartbiz.customer.entity.Customer;

public interface CustomerRepository
        extends JpaRepository<Customer, Long> {

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    boolean existsByPhone(String phone);

    boolean existsByPhoneAndIdNot(String phone, Long id);

    @Query("""
            select c from Customer c
            where (:includeInactive = true or c.active = true)
              and (:search is null
                   or lower(c.name) like lower(concat('%', :search, '%'))
                   or lower(c.email) like lower(concat('%', :search, '%'))
                   or lower(c.address) like lower(concat('%', :search, '%'))
                   or c.phone like concat('%', :search, '%'))
            """)
    Page<Customer> search(@Param("search") String search,
                          @Param("includeInactive") boolean includeInactive,
                          Pageable pageable);
}