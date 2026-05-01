package com.ordersystem.repository;

import com.ordersystem.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findByIsNewTrue();

    List<Product> findByIsNewFalse();

    Page<Product> findByIsNewTrue(Pageable pageable);

    Page<Product> findByNameContaining(String name, Pageable pageable);

    @Query("SELECT p FROM Product p WHERE p.isNew = true ORDER BY p.createdAt DESC")
    List<Product> findNewProducts();

    @Query("SELECT p FROM Product p WHERE p.price BETWEEN :minPrice AND :maxPrice")
    List<Product> findByPriceRange(BigDecimal minPrice, BigDecimal maxPrice);

    @Query("SELECT p FROM Product p WHERE p.category.id = :categoryId ORDER BY p.createdAt DESC")
    List<Product> findByCategoryId(Long categoryId);

    @Query("SELECT p FROM Product p WHERE p.category.id = :categoryId AND p.isNew = true ORDER BY p.createdAt DESC")
    List<Product> findByCategoryIdAndIsNewTrue(Long categoryId);

    @Query("SELECT p FROM Product p WHERE p.name LIKE %:keyword% OR p.description LIKE %:keyword% ORDER BY p.createdAt DESC")
    List<Product> findByKeyword(String keyword);

    @Query("SELECT p FROM Product p WHERE EXISTS (SELECT 1 FROM Product p2 WHERE p2.name = p.name AND p2.id < p.id)")
    List<Product> findDuplicateProducts();

    @Query("SELECT p.name, COUNT(p) as cnt FROM Product p GROUP BY p.name HAVING COUNT(p) > 1")
    List<Object[]> findProductNameDuplicates();

    List<Product> findByName(String name);

    @Query("SELECT p FROM Product p ORDER BY p.orderCount DESC")
    List<Product> findTopByOrderCount();

    @Query("SELECT p FROM Product p ORDER BY p.orderCount DESC")
    List<Product> findTopByOrderCount(Pageable pageable);
}