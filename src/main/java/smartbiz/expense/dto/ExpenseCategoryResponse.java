package smartbiz.expense.dto;

import smartbiz.expense.entity.ExpenseCategory;

public class ExpenseCategoryResponse {

    private Long id;
    private String name;

    public ExpenseCategoryResponse() {
    }

    public static ExpenseCategoryResponse fromEntity(ExpenseCategory category) {
        ExpenseCategoryResponse response = new ExpenseCategoryResponse();

        response.setId(category.getId());
        response.setName(category.getName());

        return response;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}