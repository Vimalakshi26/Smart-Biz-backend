package smartbiz.expense.exception;

public class ExpenseCategoryNotFoundException extends RuntimeException {

    public ExpenseCategoryNotFoundException(Long id) {
        super("Expense category not found with id: " + id);
    }
}