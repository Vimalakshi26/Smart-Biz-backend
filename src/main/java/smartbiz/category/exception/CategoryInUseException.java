package smartbiz.category.exception;

public class CategoryInUseException extends RuntimeException {
    public CategoryInUseException(Long id) {
        super("Category " + id + " has products and cannot be deleted");
    }
}