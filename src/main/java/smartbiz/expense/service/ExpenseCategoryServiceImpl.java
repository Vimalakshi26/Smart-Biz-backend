package smartbiz.expense.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import smartbiz.expense.dto.ExpenseCategoryRequest;
import smartbiz.expense.dto.ExpenseCategoryResponse;
import smartbiz.expense.entity.ExpenseCategory;
import smartbiz.expense.exception.DuplicateExpenseCategoryException;
import smartbiz.expense.exception.ExpenseCategoryInUseException;
import smartbiz.expense.exception.ExpenseCategoryNotFoundException;
import smartbiz.expense.repository.ExpenseCategoryRepository;
import smartbiz.expense.repository.ExpenseRepository;

@Service
@Transactional
public class ExpenseCategoryServiceImpl implements ExpenseCategoryService {

    private final ExpenseCategoryRepository categoryRepository;
    private final ExpenseRepository expenseRepository;

    public ExpenseCategoryServiceImpl(ExpenseCategoryRepository categoryRepository,
                                      ExpenseRepository expenseRepository) {
        this.categoryRepository = categoryRepository;
        this.expenseRepository = expenseRepository;
    }

    @Override
    public ExpenseCategoryResponse createCategory(ExpenseCategoryRequest request) {

        String name = request.getName().trim();

        if (categoryRepository.existsByNameIgnoreCase(name)) {
            throw new DuplicateExpenseCategoryException(name);
        }

        ExpenseCategory saved = categoryRepository.save(new ExpenseCategory(name));

        return ExpenseCategoryResponse.fromEntity(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ExpenseCategoryResponse> getAllCategories(int page, int size, String search,
                                                          String sortBy, String direction) {

        String term = (search == null) ? "" : search.trim();

        Sort.Direction sortDirection = direction.equalsIgnoreCase("desc")
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;

        PageRequest pageable = PageRequest.of(page, size, Sort.by(sortDirection, sortBy));

        return categoryRepository.findByNameContainingIgnoreCase(term, pageable)
                .map(ExpenseCategoryResponse::fromEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public ExpenseCategoryResponse getCategoryById(Long id) {

        return ExpenseCategoryResponse.fromEntity(findOrThrow(id));
    }

    @Override
    public ExpenseCategoryResponse updateCategory(Long id, ExpenseCategoryRequest request) {

        ExpenseCategory category = findOrThrow(id);

        String name = request.getName().trim();

        if (categoryRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw new DuplicateExpenseCategoryException(name);
        }

        category.setName(name);

        return ExpenseCategoryResponse.fromEntity(categoryRepository.save(category));
    }

    @Override
    public void deleteCategory(Long id) {

        ExpenseCategory category = findOrThrow(id);

        if (expenseRepository.existsByCategoryId(id)) {
            throw new ExpenseCategoryInUseException(id);
        }

        categoryRepository.delete(category);
    }

    private ExpenseCategory findOrThrow(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ExpenseCategoryNotFoundException(id));
    }
}