package smartbiz.product.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import smartbiz.category.entity.Category;
import smartbiz.category.exception.CategoryNotFoundException;
import smartbiz.category.repository.CategoryRepository;
import smartbiz.product.dto.ProductRequest;
import smartbiz.product.dto.ProductResponse;
import smartbiz.product.entity.Product;
import smartbiz.product.exception.DuplicateSkuException;
import smartbiz.product.exception.ProductNotFoundException;
import smartbiz.product.repository.ProductRepository;

@Service
@Transactional
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public ProductServiceImpl(ProductRepository productRepository,
                              CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    @Override
    public ProductResponse createProduct(ProductRequest request) {

        String normalizedSku = request.getSku().trim();

        if (productRepository.existsBySku(normalizedSku)) {
            throw new DuplicateSkuException(normalizedSku);
        }

        Product product = new Product(
                request.getName().trim(),
                normalizedSku,
                request.getDescription(),
                request.getPrice(),
                request.getReorderLevel());

        product.setCategory(resolveCategory(request.getCategoryId()));
        product.setTaxPercent(request.getTaxPercent());

        Product savedProduct = productRepository.save(product);

        return ProductResponse.fromEntity(savedProduct);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponse> getAllProducts(Long categoryId) {

        List<Product> products = (categoryId == null)
                ? productRepository.findByActiveTrue()
                : productRepository.findByCategoryIdAndActiveTrue(categoryId);

        return products.stream()
                .map(ProductResponse::fromEntity)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponse getProductById(Long id) {

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));

        return ProductResponse.fromEntity(product);
    }

    @Override
    public ProductResponse updateProduct(Long id, ProductRequest request) {

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));

        String updatedSku = request.getSku().trim();

        if (productRepository.existsBySkuAndIdNot(updatedSku, id)) {
            throw new DuplicateSkuException(updatedSku);
        }

        product.setName(request.getName().trim());
        product.setSku(updatedSku);
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setReorderLevel(request.getReorderLevel());
        product.setCategory(resolveCategory(request.getCategoryId()));
        product.setTaxPercent(request.getTaxPercent());

        Product updatedProduct = productRepository.save(product);

        return ProductResponse.fromEntity(updatedProduct);
    }

    @Override
    public void deleteProduct(Long id) {

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));

        product.setActive(false);
        productRepository.save(product);
    }

    private Category resolveCategory(Long categoryId) {

        if (categoryId == null) {
            return null;
        }

        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new CategoryNotFoundException(categoryId));
    }
}