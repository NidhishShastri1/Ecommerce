package com.ecommerce.product.repository;

import com.ecommerce.product.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findByCategoryId(Long categoryId);

    // For Analytics
    @Query(value = "SELECT * FROM products p WHERE p.stock_quantity < 10", nativeQuery = true)
    List<Product> findLowStockProducts();
}
