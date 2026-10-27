package smartbiz.employee.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import smartbiz.employee.entity.Employee;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    @Query("""
            select e from Employee e
            where (:includeInactive = true or e.active = true)
              and (:department is null or lower(e.department) = lower(:department))
              and (:search is null
                   or lower(e.name) like lower(concat('%', :search, '%'))
                   or lower(e.email) like lower(concat('%', :search, '%'))
                   or lower(e.designation) like lower(concat('%', :search, '%'))
                   or lower(e.department) like lower(concat('%', :search, '%'))
                   or e.phone like concat('%', :search, '%'))
            """)
    Page<Employee> search(@Param("search") String search,
                          @Param("department") String department,
                          @Param("includeInactive") boolean includeInactive,
                          Pageable pageable);
}