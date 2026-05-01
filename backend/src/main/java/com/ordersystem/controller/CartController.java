package com.ordersystem.controller;

import com.ordersystem.model.Cart;
import com.ordersystem.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    @Autowired
    private CartService cartService;

    @GetMapping
    public ResponseEntity<Cart> getCart(@RequestHeader("X-User-Id") Long userId) {
        Cart cart = cartService.getCartWithItems(userId);
        return new ResponseEntity<>(cart, HttpStatus.OK);
    }

    @PostMapping("/add")
    public ResponseEntity<Cart> addItemToCart(@RequestHeader("X-User-Id") Long userId, @RequestBody Map<String, Object> request) {
        Long productId = Long.valueOf(request.get("productId").toString());
        Integer quantity = Integer.valueOf(request.get("quantity").toString());
        
        Cart cart = cartService.addItemToCart(userId, productId, quantity);
        return new ResponseEntity<>(cart, HttpStatus.OK);
    }

    @PutMapping("/update")
    public ResponseEntity<Cart> updateItemQuantity(@RequestHeader("X-User-Id") Long userId, @RequestBody Map<String, Object> request) {
        Long productId = Long.valueOf(request.get("productId").toString());
        Integer quantity = Integer.valueOf(request.get("quantity").toString());
        
        Cart cart = cartService.updateItemQuantity(userId, productId, quantity);
        return new ResponseEntity<>(cart, HttpStatus.OK);
    }

    @DeleteMapping("/remove/{productId}")
    public ResponseEntity<Cart> removeItemFromCart(@RequestHeader("X-User-Id") Long userId, @PathVariable Long productId) {
        Cart cart = cartService.removeItemFromCart(userId, productId);
        return new ResponseEntity<>(cart, HttpStatus.OK);
    }

    @DeleteMapping("/clear")
    public ResponseEntity<Cart> clearCart(@RequestHeader("X-User-Id") Long userId) {
        Cart cart = cartService.clearCart(userId);
        return new ResponseEntity<>(cart, HttpStatus.OK);
    }

    @GetMapping("/total")
    public ResponseEntity<Map<String, Object>> getCartTotal(@RequestHeader("X-User-Id") Long userId) {
        Cart cart = cartService.getCartWithItems(userId);
        double total = cartService.calculateCartTotal(cart).doubleValue();
        int itemCount = cart.getItems().stream().mapToInt(item -> item.getQuantity()).sum();
        
        Map<String, Object> response = Map.of(
                "total", total,
                "itemCount", itemCount
        );
        
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}