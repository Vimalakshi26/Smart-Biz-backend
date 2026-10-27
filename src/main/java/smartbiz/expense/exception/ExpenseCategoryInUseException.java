package smartbiz.expense.exception;

public class ExpenseCategoryInUseException extends RuntimeException {

    public ExpenseCategoryInUseException(Long id) {
        super("Expense category " + id + " has expenses and cannot be deleted");
    }
}