package com.ordersystem.controller;

import com.ordersystem.model.Comment;
import com.ordersystem.service.CommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/comments")
public class CommentController {

    @Autowired
    private CommentService commentService;

    @PostMapping
    public ResponseEntity<Comment> createComment(@RequestHeader("X-User-Id") Long userId, @RequestBody Map<String, Object> request) {
        Long productId = Long.valueOf(request.get("productId").toString());
        Integer rating = Integer.valueOf(request.get("rating").toString());
        String content = (String) request.get("content");
        
        Comment comment = commentService.createComment(productId, userId, rating, content);
        return new ResponseEntity<>(comment, HttpStatus.CREATED);
    }

    @GetMapping("/product/{productId}")
    public ResponseEntity<List<Comment>> getCommentsByProductId(@PathVariable Long productId) {
        List<Comment> comments = commentService.getCommentsByProductId(productId);
        return new ResponseEntity<>(comments, HttpStatus.OK);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Comment>> getCommentsByUserId(@PathVariable Long userId) {
        List<Comment> comments = commentService.getCommentsByUserId(userId);
        return new ResponseEntity<>(comments, HttpStatus.OK);
    }

    @GetMapping("/rating/{productId}")
    public ResponseEntity<Map<String, Object>> getProductRating(@PathVariable Long productId) {
        Double averageRating = commentService.getAverageRatingByProductId(productId);
        Long commentCount = commentService.getCommentCountByProductId(productId);
        
        Map<String, Object> response = Map.of(
                "averageRating", averageRating != null ? averageRating : 0.0,
                "commentCount", commentCount
        );
        
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @DeleteMapping("/{commentId}")
    public ResponseEntity<Void> deleteComment(@RequestHeader("X-User-Id") Long userId, @PathVariable Long commentId) {
        commentService.deleteComment(commentId, userId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}