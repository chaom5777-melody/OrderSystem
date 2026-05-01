package com.ordersystem.repository;

import com.ordersystem.model.Cart;
import com.ordersystem.model.CartItem;
import com.ordersystem.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    
    Optional<CartItem> findByCartAndProduct(Cart cart, Product product);
    
    void deleteByCartId(Long cartId);
}