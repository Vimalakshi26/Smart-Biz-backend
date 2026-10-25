    package smartbiz.product.controller;

    import java.util.List;

    import org.springframework.http.HttpStatus;
    import org.springframework.http.ResponseEntity;
    import org.springframework.web.bind.annotation.*;

    import jakarta.validation.Valid;
    import smartbiz.product.dto.ProductRequest;
    import smartbiz.product.dto.ProductResponse;
    import smartbiz.product.service.ProductService;

    @RestController
    @RequestMapping("/api/products")
    public class ProductController {

        private final ProductService productService;

        public ProductController(ProductService productService) {
            this.productService = productService;
        }

        @PostMapping
        public ResponseEntity<ProductResponse> createProduct(
                @Valid @RequestBody ProductRequest request) {

            ProductResponse response = productService.createProduct(request);

            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        }

        @GetMapping
        public ResponseEntity<List<ProductResponse>> getAllProducts(
                @RequestParam(required = false) Long categoryId) {

            return ResponseEntity.ok(productService.getAllProducts(categoryId));
        }

        @GetMapping("/{id}")
        public ResponseEntity<ProductResponse> getProductById(
                @PathVariable Long id) {

            return ResponseEntity.ok(productService.getProductById(id));
        }

        @PutMapping("/{id}")
        public ResponseEntity<ProductResponse> updateProduct(
                @PathVariable Long id,
                @Valid @RequestBody ProductRequest request) {

            return ResponseEntity.ok(
                    productService.updateProduct(id, request));
        }

        @DeleteMapping("/{id}")
        public ResponseEntity<Void> deleteProduct(
                @PathVariable Long id) {

            productService.deleteProduct(id);

            return ResponseEntity.noContent().build();
        }
    }