package nawal.enset.ma.inventory.query.repository;

import nawal.enset.ma.commonapi.enumirations.ProductStatus;
import nawal.enset.ma.inventory.query.entity.Product;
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
