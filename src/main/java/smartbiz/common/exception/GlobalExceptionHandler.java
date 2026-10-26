
package smartbiz.common.exception;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import smartbiz.product.exception.ProductNotFoundException;
import smartbiz.purchase.exception.InvalidPurchaseStateException;
import smartbiz.purchase.exception.PurchaseNotFoundException;
import smartbiz.sales.exception.InvalidSaleStateException;
import smartbiz.sales.exception.SaleNotFoundException;
import smartbiz.supplier.exception.DuplicateSupplierException;
import smartbiz.supplier.exception.SupplierNotFoundException;
import smartbiz.product.exception.DuplicateSkuException;

import smartbiz.customer.exception.CustomerNotFoundException;
import smartbiz.inventory.exception.InsufficientStockException;
import smartbiz.invoice.exception.DuplicateInvoiceException;
import smartbiz.invoice.exception.InvalidInvoiceStateException;
import smartbiz.invoice.exception.InvoiceNotFoundException;

@RestControllerAdvice
public class GlobalExceptionHandler {

        private Map<String, Object> createError(
                        int status, String message, String path) {

                Map<String, Object> body = new LinkedHashMap<>();
                body.put("status", status);
                body.put("message", message);
                body.put("path", path);

                return body;
        }

        @ExceptionHandler(CustomerNotFoundException.class)
        public ResponseEntity<Map<String, Object>> handleNotFound(
                        CustomerNotFoundException ex,
                        HttpServletRequest request) {

                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                                .body(createError(
                                                404,
                                                "Customer not found",
                                                request.getRequestURI()));
        }

        @ExceptionHandler(MethodArgumentNotValidException.class)
        public ResponseEntity<Map<String, Object>> handleValidation(
                        MethodArgumentNotValidException ex,
                        HttpServletRequest request) {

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

                Map<String, Object> body = createError(
                                400,
                                "Validation failed",
                                request.getRequestURI());

                body.put("errors", errors);

                return ResponseEntity.badRequest().body(body);
        }

        @ExceptionHandler(HttpMessageNotReadableException.class)
        public ResponseEntity<Map<String, Object>> handleInvalidJson(
                        HttpMessageNotReadableException ex,
                        HttpServletRequest request) {

                return ResponseEntity.badRequest()
                                .body(createError(
                                                400,
                                                "Invalid or missing request body",
                                                request.getRequestURI()));
        }

        @ExceptionHandler(IllegalArgumentException.class)
        public ResponseEntity<Map<String, Object>> handleBadRequest(
                        IllegalArgumentException ex,
                        HttpServletRequest request) {

                return ResponseEntity.badRequest()
                                .body(createError(
                                                400,
                                                ex.getMessage(),
                                                request.getRequestURI()));
        }

        @ExceptionHandler(DataIntegrityViolationException.class)
        public ResponseEntity<Map<String, Object>> handleDataIntegrity(
                        DataIntegrityViolationException ex,
                        HttpServletRequest request) {

                return ResponseEntity.status(HttpStatus.CONFLICT)
                                .body(createError(
                                                409,
                                                "Request conflicts with existing data or database constraints",
                                                request.getRequestURI()));
        }

        @ExceptionHandler(ProductNotFoundException.class)
        public ResponseEntity<Map<String, String>> handleProductNotFound(
                        ProductNotFoundException ex) {

                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                                .body(Map.of("error", ex.getMessage()));
        }

        @ExceptionHandler(DuplicateSkuException.class)
        public ResponseEntity<Map<String, String>> handleDuplicateSku(
                        DuplicateSkuException ex) {

                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                .body(Map.of("error", ex.getMessage()));
        }

        @ExceptionHandler(InsufficientStockException.class)
        public ResponseEntity<String> handleInsufficientStock(InsufficientStockException ex) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body(ex.getMessage());
        }

        @ExceptionHandler(SupplierNotFoundException.class)
        public ResponseEntity<String> handleSupplierNotFound(SupplierNotFoundException ex) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
        }

        @ExceptionHandler(DuplicateSupplierException.class)
        public ResponseEntity<String> handleDuplicateSupplier(DuplicateSupplierException ex) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body(ex.getMessage());
        }

        @ExceptionHandler(PurchaseNotFoundException.class)
        public ResponseEntity<String> handlePurchaseNotFound(PurchaseNotFoundException ex) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
        }

        @ExceptionHandler(InvalidPurchaseStateException.class)
        public ResponseEntity<String> handleInvalidPurchaseState(InvalidPurchaseStateException ex) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body(ex.getMessage());
        }

        @ExceptionHandler(SaleNotFoundException.class)
        public ResponseEntity<String> handleSaleNotFound(SaleNotFoundException ex) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
        }

        @ExceptionHandler(InvalidSaleStateException.class)
        public ResponseEntity<String> handleInvalidSaleState(InvalidSaleStateException ex) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body(ex.getMessage());
        }

        @ExceptionHandler(InvoiceNotFoundException.class)
        public ResponseEntity<String> handleInvoiceNotFound(InvoiceNotFoundException ex) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
        }

        @ExceptionHandler(DuplicateInvoiceException.class)
        public ResponseEntity<String> handleDuplicateInvoice(DuplicateInvoiceException ex) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body(ex.getMessage());
        }

        @ExceptionHandler(InvalidInvoiceStateException.class)
        public ResponseEntity<String> handleInvalidInvoiceState(InvalidInvoiceStateException ex) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body(ex.getMessage());
        }
}
