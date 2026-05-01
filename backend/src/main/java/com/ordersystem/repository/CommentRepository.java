package com.ordersystem.repository;

import com.ordersystem.model.Comment;
import com.ordersystem.model.Product;
import com.ordersystem.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface CommentRepository extends JpaRepository<Comment, Long> {
    
    List<Comment> findByProductId(Long productId);
    
    List<Comment> findByUserId(Long userId);
    
    Optional<Comment> findByProductIdAndUserId(Long productId, Long userId);
    
    @Query("SELECT AVG(c.rating) FROM Comment c WHERE c.product.id = :productId")
    Double findAverageRatingByProductId(@Param("productId") Long productId);
    
    @Query("SELECT COUNT(c) FROM Comment c WHERE c.product.id = :productId")
    Long countByProductId(@Param("productId") Long productId);
}