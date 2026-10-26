package smartbiz.purchase.exception;

public class InvalidPurchaseStateException extends RuntimeException {

    public InvalidPurchaseStateException(String message) {
        super(message);
    }
}