package com.ordersystem.service;

import com.ordersystem.model.Cart;
import com.ordersystem.model.Comment;
import com.ordersystem.model.Order;
import com.ordersystem.model.Product;
import com.ordersystem.repository.CartRepository;
import com.ordersystem.repository.CommentRepository;
import com.ordersystem.repository.OrderRepository;
import com.ordersystem.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class RecommendationService {

    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final CommentRepository commentRepository;
    private final CartRepository cartRepository;

    public RecommendationService(
            ProductRepository productRepository,
            OrderRepository orderRepository,
            CommentRepository commentRepository,
            CartRepository cartRepository) {
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
        this.commentRepository = commentRepository;
        this.cartRepository = cartRepository;
    }

    public List<Product> recommendProductsBasedOnOrderHistory(Long userId, int limit) {
        if (limit <= 0) {
            return List.of();
        }

        List<Order> orders = orderRepository.findAll();
        Set<Long> purchasedProductIds = extractProductIds(orders);
        Set<Long> categoryIds = purchasedProductIds.stream()
                .map(productRepository::findById)
                .flatMap(Optional::stream)
                .map(Product::getCategory)
                .filter(Objects::nonNull)
                .map(category -> category.getId())
                .collect(Collectors.toSet());

        List<Product> candidates = productRepository.findAll().stream()
                .filter(product -> product.getCategory() != null)
                .filter(product -> categoryIds.contains(product.getCategory().getId()))
                .filter(product -> !purchasedProductIds.contains(product.getId()))
                .sorted(byRatingThenCommentsThenStock())
                .limit(limit)
                .collect(Collectors.toList());

        return fillWithPopularProducts(candidates, purchasedProductIds, limit);
    }

    public List<Product> recommendProductsBasedOnComments(Long userId, int limit) {
        if (limit <= 0) {
            return List.of();
        }

        List<Comment> userComments = commentRepository.findByUserId(userId);
        Set<Long> commentedProductIds = userComments.stream()
                .map(comment -> comment.getProduct().getId())
                .collect(Collectors.toSet());
        Set<Long> preferredCategoryIds = userComments.stream()
                .filter(comment -> comment.getRating() != null && comment.getRating() >= 4)
                .map(Comment::getProduct)
                .filter(Objects::nonNull)
                .map(Product::getCategory)
                .filter(Objects::nonNull)
                .map(category -> category.getId())
                .collect(Collectors.toSet());

        List<Product> candidates = productRepository.findAll().stream()
                .filter(product -> product.getCategory() != null)
                .filter(product -> preferredCategoryIds.contains(product.getCategory().getId()))
                .filter(product -> !commentedProductIds.contains(product.getId()))
                .sorted(byRatingThenCommentsThenStock())
                .limit(limit)
                .collect(Collectors.toList());

        return fillWithPopularProducts(candidates, commentedProductIds, limit);
    }

    public List<Product> recommendProductsBasedOnCart(Long userId, int limit) {
        if (limit <= 0) {
            return List.of();
        }

        Optional<Cart> cartOptional = cartRepository.findByUserIdWithItems(userId);
        if (cartOptional.isEmpty()) {
            return recommendPopularProducts(limit);
        }

        Cart cart = cartOptional.get();
        Set<Long> cartProductIds = cart.getItems().stream()
                .map(item -> item.getProduct().getId())
                .collect(Collectors.toSet());
        Set<Long> categoryIds = cart.getItems().stream()
                .map(item -> item.getProduct().getCategory())
                .filter(Objects::nonNull)
                .map(category -> category.getId())
                .collect(Collectors.toSet());

        List<Product> candidates = productRepository.findAll().stream()
                .filter(product -> product.getCategory() != null)
                .filter(product -> categoryIds.contains(product.getCategory().getId()))
                .filter(product -> !cartProductIds.contains(product.getId()))
                .sorted(byRatingThenCommentsThenStock())
                .limit(limit)
                .collect(Collectors.toList());

        return fillWithPopularProducts(candidates, cartProductIds, limit);
    }

    public List<Product> recommendPopularProducts(int limit) {
        if (limit <= 0) {
            return List.of();
        }

        // 使用Pageable来限制返回的数量，确保只获取前limit个商品
        org.springframework.data.domain.PageRequest pageRequest = org.springframework.data.domain.PageRequest.of(0,
                limit);
        return productRepository.findTopByOrderCount(pageRequest);
    }

    public List<Product> getPersonalizedRecommendations(Long userId, int limit) {
        if (limit <= 0) {
            return List.of();
        }

        int segmentLimit = Math.max(1, limit / 3);
        Set<Product> merged = new LinkedHashSet<>();
        merged.addAll(recommendProductsBasedOnComments(userId, segmentLimit));
        merged.addAll(recommendProductsBasedOnCart(userId, segmentLimit));
        merged.addAll(recommendProductsBasedOnOrderHistory(userId, segmentLimit));

        if (merged.size() < limit) {
            merged.addAll(recommendPopularProducts(limit));
        }

        return new ArrayList<>(merged).subList(0, Math.min(merged.size(), limit));
    }

    private Set<Long> extractProductIds(List<Order> orders) {
        Set<Long> productIds = new HashSet<>();
        for (Order order : orders) {
            if (order.getItems() == null) {
                continue;
            }
            for (Map<String, Object> item : order.getItems()) {
                Object productId = item.get("productId");
                if (productId != null) {
                    productIds.add(Long.valueOf(productId.toString()));
                }
            }
        }
        return productIds;
    }

    private List<Product> fillWithPopularProducts(List<Product> seed, Set<Long> excludedIds, int limit) {
        LinkedHashSet<Product> merged = new LinkedHashSet<>(seed);
        if (merged.size() >= limit) {
            return new ArrayList<>(merged).subList(0, limit);
        }

        // 获取所有商品，然后过滤掉已排除的商品，最后限制数量
        List<Product> popularProducts = productRepository.findTopByOrderCount().stream()
                .filter(product -> !excludedIds.contains(product.getId()))
                .limit(limit)
                .collect(Collectors.toList());
        merged.addAll(popularProducts);

        return new ArrayList<>(merged).subList(0, Math.min(merged.size(), limit));
    }

    private Comparator<Product> byRatingThenCommentsThenStock() {
        return Comparator
                .comparingInt(Product::getOrderCount).reversed()
                .thenComparingDouble(Product::getAverageRating).reversed()
                .thenComparing(Product::getCommentCount, Comparator.reverseOrder())
                .thenComparing(Product::getStock, Comparator.reverseOrder());
    }
}
