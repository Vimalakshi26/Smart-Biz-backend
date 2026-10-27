package smartbiz.expense.service;

import java.math.RoundingMode;
import java.time.LocalDate;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import smartbiz.expense.dto.ExpenseRequest;
import smartbiz.expense.dto.ExpenseResponse;
import smartbiz.expense.entity.Expense;
import smartbiz.expense.entity.ExpenseCategory;
import smartbiz.expense.exception.ExpenseCategoryNotFoundException;
import smartbiz.expense.exception.ExpenseNotFoundException;
import smartbiz.expense.repository.ExpenseCategoryRepository;
import smartbiz.expense.repository.ExpenseRepository;
import smartbiz.payment.entity.PaymentMethod;

@Service
@Transactional
public class ExpenseServiceImpl implements ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final ExpenseCategoryRepository categoryRepository;

    public ExpenseServiceImpl(ExpenseRepository expenseRepository,
                              ExpenseCategoryRepository categoryRepository) {
        this.expenseRepository = expenseRepository;
        this.categoryRepository = categoryRepository;
    }

    @Override
    public ExpenseResponse createExpense(ExpenseRequest request) {

        Expense expense = new Expense();
        apply(expense, request);

        return ExpenseResponse.fromEntity(expenseRepository.save(expense));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ExpenseResponse> getAllExpenses(int page, int size, Long categoryId, PaymentMethod method,
                                                LocalDate fromDate, LocalDate toDate, String search,
                                                String sortBy, String direction) {

        String term = (search == null || search.isBlank()) ? null : search.trim();

        Sort.Direction sortDirection = direction.equalsIgnoreCase("asc")
                ? Sort.Direction.ASC
                : Sort.Direction.DESC;

        PageRequest pageable = PageRequest.of(page, size, Sort.by(sortDirection, sortBy));

        return expenseRepository.search(categoryId, method, fromDate, toDate, term, pageable)
                .map(ExpenseResponse::fromEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public ExpenseResponse getExpenseById(Long id) {

        return ExpenseResponse.fromEntity(findOrThrow(id));
    }

    @Override
    public ExpenseResponse updateExpense(Long id, ExpenseRequest request) {

        Expense expense = findOrThrow(id);
        apply(expense, request);

        return ExpenseResponse.fromEntity(expenseRepository.save(expense));
    }

    @Override
    public void deleteExpense(Long id) {

        expenseRepository.delete(findOrThrow(id));
    }

    private Expense findOrThrow(Long id) {
        return expenseRepository.findById(id)
                .orElseThrow(() -> new ExpenseNotFoundException(id));
    }

    private void apply(Expense expense, ExpenseRequest request) {

        ExpenseCategory category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ExpenseCategoryNotFoundException(request.getCategoryId()));

        expense.setCategory(category);
        expense.setAmount(request.getAmount().setScale(2, RoundingMode.HALF_UP));
        expense.setExpenseDate(request.getExpenseDate());
        expense.setPaymentMethod(request.getPaymentMethod());

        String description = request.getDescription();
        expense.setDescription((description == null || description.isBlank()) ? null : description.trim());
    }
}