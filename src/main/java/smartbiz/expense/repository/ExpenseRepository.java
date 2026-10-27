package smartbiz.expense.repository;

import java.time.LocalDate;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import smartbiz.expense.entity.Expense;
import smartbiz.payment.entity.PaymentMethod;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    boolean existsByCategoryId(Long categoryId);

    @Query(value = """
            select e from Expense e
            join fetch e.category c
            where (:categoryId is null or c.id = :categoryId)
              and (:method is null or e.paymentMethod = :method)
              and (:fromDate is null or e.expenseDate >= :fromDate)
              and (:toDate is null or e.expenseDate <= :toDate)
              and (:search is null
                   or lower(e.description) like lower(concat('%', :search, '%'))
                   or lower(c.name) like lower(concat('%', :search, '%')))
            """,
           countQuery = """
            select count(e) from Expense e
            join e.category c
            where (:categoryId is null or c.id = :categoryId)
              and (:method is null or e.paymentMethod = :method)
              and (:fromDate is null or e.expenseDate >= :fromDate)
              and (:toDate is null or e.expenseDate <= :toDate)
              and (:search is null
                   or lower(e.description) like lower(concat('%', :search, '%'))
                   or lower(c.name) like lower(concat('%', :search, '%')))
            """)
    Page<Expense> search(@Param("categoryId") Long categoryId,
                         @Param("method") PaymentMethod method,
                         @Param("fromDate") LocalDate fromDate,
                         @Param("toDate") LocalDate toDate,
                         @Param("search") String search,
                         Pageable pageable);
}