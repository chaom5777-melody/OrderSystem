package com.ordersystem.controller;

import com.ordersystem.model.Product;
import com.ordersystem.service.RecommendationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recommendations")
public class RecommendationController {

    @Autowired
    private RecommendationService recommendationService;

    @GetMapping("/personalized")
    public ResponseEntity<List<Product>> getPersonalizedRecommendations(
            @RequestHeader("X-User-Id") Long userId,
            @RequestParam(defaultValue = "10") int limit) {
        List<Product> recommendations = recommendationService.getPersonalizedRecommendations(userId, limit);
        return new ResponseEntity<>(recommendations, HttpStatus.OK);
    }

    @GetMapping("/popular")
    public ResponseEntity<List<Product>> getPopularProducts(
            @RequestParam(defaultValue = "10") int limit) {
        List<Product> popularProducts = recommendationService.recommendPopularProducts(limit);
        return new ResponseEntity<>(popularProducts, HttpStatus.OK);
    }

    @GetMapping("/cart-based")
    public ResponseEntity<List<Product>> getCartBasedRecommendations(
            @RequestHeader("X-User-Id") Long userId,
            @RequestParam(defaultValue = "5") int limit) {
        List<Product> recommendations = recommendationService.recommendProductsBasedOnCart(userId, limit);
        return new ResponseEntity<>(recommendations, HttpStatus.OK);
    }

    @GetMapping("/order-based")
    public ResponseEntity<List<Product>> getOrderBasedRecommendations(
            @RequestHeader("X-User-Id") Long userId,
            @RequestParam(defaultValue = "5") int limit) {
        List<Product> recommendations = recommendationService.recommendProductsBasedOnOrderHistory(userId, limit);
        return new ResponseEntity<>(recommendations, HttpStatus.OK);
    }

    @GetMapping("/comment-based")
    public ResponseEntity<List<Product>> getCommentBasedRecommendations(
            @RequestHeader("X-User-Id") Long userId,
            @RequestParam(defaultValue = "5") int limit) {
        List<Product> recommendations = recommendationService.recommendProductsBasedOnComments(userId, limit);
        return new ResponseEntity<>(recommendations, HttpStatus.OK);
    }
}