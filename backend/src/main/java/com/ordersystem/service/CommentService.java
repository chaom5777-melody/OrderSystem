package com.ordersystem.service;

import com.ordersystem.model.Comment;
import com.ordersystem.model.Product;
import com.ordersystem.model.User;
import com.ordersystem.repository.CommentRepository;
import com.ordersystem.repository.ProductRepository;
import com.ordersystem.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class CommentService {

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private UserRepository userRepository;

    @Transactional
    public Comment createComment(Long productId, Long userId, Integer rating, String content) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found"));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        // 检查用户是否已经评论过该产品
        Optional<Comment> existingComment = commentRepository.findByProductIdAndUserId(productId, userId);
        if (existingComment.isPresent()) {
            throw new IllegalArgumentException("User has already commented on this product");
        }

        // 验证评分范围
        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException("Rating must be between 1 and 5");
        }

        Comment comment = new Comment(product, user, rating, content);
        Comment savedComment = commentRepository.save(comment);

        // 更新产品的平均评分和评论数
        updateProductRating(productId);

        return savedComment;
    }

    private void updateProductRating(Long productId) {
        Double averageRating = commentRepository.findAverageRatingByProductId(productId);
        Long commentCount = commentRepository.countByProductId(productId);

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found"));

        product.setAverageRating(averageRating);
        product.setCommentCount(commentCount.intValue());
        productRepository.save(product);
    }

    public List<Comment> getCommentsByProductId(Long productId) {
        return commentRepository.findByProductId(productId);
    }

    public List<Comment> getCommentsByUserId(Long userId) {
        return commentRepository.findByUserId(userId);
    }

    public Double getAverageRatingByProductId(Long productId) {
        return commentRepository.findAverageRatingByProductId(productId);
    }

    public Long getCommentCountByProductId(Long productId) {
        return commentRepository.countByProductId(productId);
    }

    @Transactional
    public void deleteComment(Long commentId, Long userId) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new IllegalArgumentException("Comment not found"));
        
        if (!comment.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("User can only delete their own comments");
        }
        
        Long productId = comment.getProduct().getId();
        commentRepository.delete(comment);
        
        // 更新产品的平均评分和评论数
        updateProductRating(productId);
    }
}