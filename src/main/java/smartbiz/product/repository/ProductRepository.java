
package smartbiz.product.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import smartbiz.product.entity.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {

    boolean existsBySku(String sku);

    boolean existsBySkuAndIdNot(String sku, Long id);
}
