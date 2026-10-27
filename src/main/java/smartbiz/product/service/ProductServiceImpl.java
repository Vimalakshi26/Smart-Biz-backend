package smartbiz.product.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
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
        product.setCostPrice(request.getCostPrice());
        product.setUnit(request.getUnit());

        return ProductResponse.fromEntity(productRepository.save(product));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> getAllProducts(int page, int size, String search, Long categoryId,
                                                String sortBy, String direction,
                                                boolean includeInactive) {

        String term = (search == null || search.isBlank()) ? null : search.trim();

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        PageRequest pageable = PageRequest.of(page, size, sort);

        return productRepository.search(term, categoryId, includeInactive, pageable)
                .map(ProductResponse::fromEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponse getProductById(Long id) {

        return ProductResponse.fromEntity(findOrThrow(id));
    }

    @Override
    public ProductResponse updateProduct(Long id, ProductRequest request) {

        Product product = findOrThrow(id);

        String updatedSku = request.getSku().trim();

        if (productRepository.existsBySkuAndIdNot(updatedSku, id)) {
            throw new DuplicateSkuException(updatedSku);
        }

        product.setName(request.getName().trim());
        product.setSku(updatedSku);
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setCategory(resolveCategory(request.getCategoryId()));

        if (request.getReorderLevel() != null) {
            product.setReorderLevel(request.getReorderLevel());
        }
        if (request.getTaxPercent() != null) {
            product.setTaxPercent(request.getTaxPercent());
        }
        if (request.getCostPrice() != null) {
            product.setCostPrice(request.getCostPrice());
        }
        if (request.getUnit() != null && !request.getUnit().isBlank()) {
            product.setUnit(request.getUnit());
        }

        return ProductResponse.fromEntity(productRepository.save(product));
    }

    @Override
    public void deleteProduct(Long id) {

        Product product = findOrThrow(id);

        product.setActive(false);
        productRepository.save(product);
    }

    @Override
    public ProductResponse activateProduct(Long id) {

        Product product = findOrThrow(id);

        product.setActive(true);

        return ProductResponse.fromEntity(productRepository.save(product));
    }

    private Product findOrThrow(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    private Category resolveCategory(Long categoryId) {

        if (categoryId == null) {
            return null;
        }

        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new CategoryNotFoundException(categoryId));
    }
}