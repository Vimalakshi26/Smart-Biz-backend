package smartbiz.expense.service;

import java.time.LocalDate;

import org.springframework.data.domain.Page;

import smartbiz.expense.dto.ExpenseRequest;
import smartbiz.expense.dto.ExpenseResponse;
import smartbiz.payment.entity.PaymentMethod;

public interface ExpenseService {

    ExpenseResponse createExpense(ExpenseRequest request);

    Page<ExpenseResponse> getAllExpenses(int page, int size, Long categoryId, PaymentMethod method,
                                         LocalDate fromDate, LocalDate toDate, String search,
                                         String sortBy, String direction);

    ExpenseResponse getExpenseById(Long id);

    ExpenseResponse updateExpense(Long id, ExpenseRequest request);

    void deleteExpense(Long id);
}