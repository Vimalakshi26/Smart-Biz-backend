package smartbiz.expense.service;

import org.springframework.data.domain.Page;

import smartbiz.expense.dto.ExpenseCategoryRequest;
import smartbiz.expense.dto.ExpenseCategoryResponse;

public interface ExpenseCategoryService {

    ExpenseCategoryResponse createCategory(ExpenseCategoryRequest request);

    Page<ExpenseCategoryResponse> getAllCategories(int page, int size, String search,
                                                   String sortBy, String direction);

    ExpenseCategoryResponse getCategoryById(Long id);

    ExpenseCategoryResponse updateCategory(Long id, ExpenseCategoryRequest request);

    void deleteCategory(Long id);
}