package com.scente.ecommerce.repository;

import com.scente.ecommerce.model.Product;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    Page<Product> findByIsActiveTrue(Pageable pageable);

    Optional<Product> findBySku(String sku);

    // Search with optional filters
    @Query("SELECT p FROM Product p WHERE p.isActive = true " +
           "AND (:name IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%',:name,'%'))) " +
           "AND (:categoryId IS NULL OR p.category.id = :categoryId) " +
           "AND (:minPrice IS NULL OR p.price >= :minPrice) " +
           "AND (:maxPrice IS NULL OR p.price <= :maxPrice)")
    Page<Product> searchProducts(
        @org.springframework.data.repository.query.Param("name") String name,
        @org.springframework.data.repository.query.Param("categoryId") Long categoryId,
        @org.springframework.data.repository.query.Param("minPrice") BigDecimal minPrice,
        @org.springframework.data.repository.query.Param("maxPrice") BigDecimal maxPrice,
        Pageable pageable
    );
}
