package smartbiz.invoice.exception;

public class DuplicateInvoiceException extends RuntimeException {

    public DuplicateInvoiceException(Long saleId) {
        super("An invoice already exists for sale " + saleId);
    }
}