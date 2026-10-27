package smartbiz.common.exception;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.PessimisticLockingFailureException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import jakarta.servlet.http.HttpServletRequest;
import smartbiz.category.exception.CategoryNotFoundException;
import smartbiz.customer.exception.CustomerNotFoundException;
import smartbiz.customer.exception.DuplicateCustomerException;
import smartbiz.employee.exception.DuplicateEmployeeException;
import smartbiz.employee.exception.EmployeeNotFoundException;
import smartbiz.expense.exception.DuplicateExpenseCategoryException;
import smartbiz.expense.exception.ExpenseCategoryInUseException;
import smartbiz.expense.exception.ExpenseCategoryNotFoundException;
import smartbiz.expense.exception.ExpenseNotFoundException;
import smartbiz.inventory.exception.InsufficientStockException;
import smartbiz.invoice.exception.DuplicateInvoiceException;
import smartbiz.invoice.exception.InvalidInvoiceStateException;
import smartbiz.invoice.exception.InvoiceNotFoundException;
import smartbiz.payment.exception.PaymentExceedsBalanceException;
import smartbiz.product.exception.DuplicateSkuException;
import smartbiz.product.exception.ProductNotFoundException;
import smartbiz.purchase.exception.InvalidPurchaseStateException;
import smartbiz.purchase.exception.PurchaseNotFoundException;
import smartbiz.sales.exception.InvalidSaleStateException;
import smartbiz.sales.exception.SaleNotFoundException;
import smartbiz.supplier.exception.DuplicateSupplierException;
import smartbiz.supplier.exception.SupplierNotFoundException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private Map<String, Object> body(HttpStatus status, String message, HttpServletRequest request) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", status.value());
        body.put("message", message);
        body.put("path", request.getRequestURI());
        return body;
    }

    private ResponseEntity<Map<String, Object>> respond(
            HttpStatus status, String message, HttpServletRequest request) {
        return ResponseEntity.status(status).body(body(status, message, request));
    }

    @ExceptionHandler({
            CustomerNotFoundException.class,
            ProductNotFoundException.class,
            CategoryNotFoundException.class,
            SupplierNotFoundException.class,
            PurchaseNotFoundException.class,
            SaleNotFoundException.class,
            InvoiceNotFoundException.class,
            ExpenseNotFoundException.class,
            ExpenseCategoryNotFoundException.class,
            EmployeeNotFoundException.class
    })
    public ResponseEntity<Map<String, Object>> handleNotFound(
            RuntimeException ex, HttpServletRequest request) {
        return respond(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<Map<String, Object>> handleUnknownUrl(
            NoResourceFoundException ex, HttpServletRequest request) {
        return respond(HttpStatus.NOT_FOUND,
                "No endpoint found for " + request.getRequestURI(), request);
    }

    @ExceptionHandler({
            DuplicateCustomerException.class,
            DuplicateSkuException.class,
            DuplicateSupplierException.class,
            DuplicateEmployeeException.class,
            DuplicateExpenseCategoryException.class,
            ExpenseCategoryInUseException.class,
            DuplicateInvoiceException.class,
            InvalidPurchaseStateException.class,
            InvalidSaleStateException.class,
            InvalidInvoiceStateException.class,
            InsufficientStockException.class,
            PaymentExceedsBalanceException.class
    })
    public ResponseEntity<Map<String, Object>> handleConflict(
            RuntimeException ex, HttpServletRequest request) {
        return respond(HttpStatus.CONFLICT, ex.getMessage(), request);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, Object>> handleDataIntegrity(
            DataIntegrityViolationException ex, HttpServletRequest request) {
        log.warn("Data integrity violation on {}: {}", request.getRequestURI(),
                ex.getMostSpecificCause().getMessage());
        return respond(HttpStatus.CONFLICT,
                "Request conflicts with existing data or database constraints", request);
    }

    @ExceptionHandler(PessimisticLockingFailureException.class)
    public ResponseEntity<Map<String, Object>> handleLockFailure(
            PessimisticLockingFailureException ex, HttpServletRequest request) {
        log.warn("Lock failure on {}: {}", request.getRequestURI(), ex.getMessage());
        return respond(HttpStatus.CONFLICT,
                "The record is being changed by another request. Please try again.", request);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(
            MethodArgumentNotValidException ex, HttpServletRequest request) {

        Map<String, String> errors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .collect(Collectors.toMap(
                        error -> error.getField(),
                        error -> error.getDefaultMessage() == null
                                ? "Invalid value"
                                : error.getDefaultMessage(),
                        (first, second) -> first,
                        LinkedHashMap::new));

        Map<String, Object> body = body(HttpStatus.BAD_REQUEST, "Validation failed", request);
        body.put("errors", errors);

        return ResponseEntity.badRequest().body(body);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidBody(
            HttpMessageNotReadableException ex, HttpServletRequest request) {
        return respond(HttpStatus.BAD_REQUEST,
                "Invalid or missing request body. Check the JSON syntax and field values "
                        + "(for example enum values and date formats).", request);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, Object>> handleTypeMismatch(
            MethodArgumentTypeMismatchException ex, HttpServletRequest request) {

        String message = "Invalid value '" + ex.getValue() + "' for parameter '" + ex.getName() + "'";

        Class<?> type = ex.getRequiredType();
        if (type != null && type.isEnum()) {
            message += ". Allowed values: " + Arrays.stream(type.getEnumConstants())
                    .map(Object::toString)
                    .collect(Collectors.joining(", "));
        }

        return respond(HttpStatus.BAD_REQUEST, message, request);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<Map<String, Object>> handleMissingParameter(
            MissingServletRequestParameterException ex, HttpServletRequest request) {
        return respond(HttpStatus.BAD_REQUEST,
                "Required parameter '" + ex.getParameterName() + "' is missing", request);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleBadRequest(
            IllegalArgumentException ex, HttpServletRequest request) {
        return respond(HttpStatus.BAD_REQUEST, ex.getMessage(), request);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<Map<String, Object>> handleMethodNotSupported(
            HttpRequestMethodNotSupportedException ex, HttpServletRequest request) {

        HttpHeaders headers = new HttpHeaders();
        if (ex.getSupportedHttpMethods() != null) {
            headers.setAllow(ex.getSupportedHttpMethods());
        }

        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED)
                .headers(headers)
                .body(body(HttpStatus.METHOD_NOT_ALLOWED,
                        "Method " + ex.getMethod() + " is not supported for this endpoint", request));
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<Map<String, Object>> handleMediaType(
            HttpMediaTypeNotSupportedException ex, HttpServletRequest request) {
        return respond(HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                "Content type is not supported. Send the body as application/json.", request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleUnexpected(
            Exception ex, HttpServletRequest request) {
        log.error("Unexpected error on {} {}", request.getMethod(), request.getRequestURI(), ex);
        return respond(HttpStatus.INTERNAL_SERVER_ERROR,
                "An unexpected error occurred. Please try again later.", request);
    }
}