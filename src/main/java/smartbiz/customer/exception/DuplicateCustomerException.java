package smartbiz.customer.exception;

public class DuplicateCustomerException extends RuntimeException {

    public DuplicateCustomerException(String field, String value) {
        super("Customer with " + field + " '" + value + "' already exists");
    }
}