package smartbiz.product.service;

import org.springframework.data.domain.Page;

import smartbiz.product.dto.ProductRequest;
import smartbiz.product.dto.ProductResponse;

public interface ProductService {

    ProductResponse createProduct(ProductRequest request);

    Page<ProductResponse> getAllProducts(int page, int size, String search, Long categoryId,
                                         String sortBy, String direction, boolean includeInactive);

    ProductResponse getProductById(Long id);

    ProductResponse updateProduct(Long id, ProductRequest request);

    void deleteProduct(Long id);

    ProductResponse activateProduct(Long id);
}