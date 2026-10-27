package smartbiz.expense.exception;

public class DuplicateExpenseCategoryException extends RuntimeException {

    public DuplicateExpenseCategoryException(String name) {
        super("Expense category '" + name + "' already exists");
    }
}