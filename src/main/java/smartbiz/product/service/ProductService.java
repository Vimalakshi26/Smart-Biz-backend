package smartbiz.product.service;

import java.util.List;

import smartbiz.product.dto.ProductRequest;
import smartbiz.product.dto.ProductResponse;

public interface ProductService {

    ProductResponse createProduct(ProductRequest request);

    List<ProductResponse> getAllProducts(Long categoryId);

    ProductResponse getProductById(Long id);

    ProductResponse updateProduct(Long id, ProductRequest request);

    void deleteProduct(Long id);
}