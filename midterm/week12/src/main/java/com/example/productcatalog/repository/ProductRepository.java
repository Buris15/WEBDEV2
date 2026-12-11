package com.example.productcatalog.repository;

import com.example.productcatalog.model.Product;
import com.example.productcatalog.model.ProductStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    Optional<Product> findBySku(String sku);

    boolean existsBySku(String sku);

    boolean existsByCategory_Id(Long categoryId);

    Page<Product> findByCategory_Id(Long categoryId, Pageable pageable);

    Page<Product> findByCategory_IdAndStatus(Long categoryId, ProductStatus status, Pageable pageable);

    @Query("SELECT p FROM Product p WHERE p.status = :status")
    Page<Product> findByStatus(@Param("status") ProductStatus status, Pageable pageable);
}
