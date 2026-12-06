package ma.enset.inventory.query.repository;

import ma.enset.commonapi.enumirations.ProductStatus;
import ma.enset.inventory.query.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, String> {
    Page<Product> findByCategoryId(String categoryId, Pageable pageable);
    Page<Product> findByStatus(ProductStatus status, Pageable pageable);
    Page<Product> findByCategoryIdAndStatus(String categoryId, ProductStatus status, Pageable pageable);
    long countByCategoryId(String categoryId);
    long countByStatus(ProductStatus status);
    long countByCategoryIdAndStatus(String categoryId, ProductStatus status);
}
