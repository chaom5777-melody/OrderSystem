package com.ordersystem.service;

import com.ordersystem.model.Cart;
import com.ordersystem.model.CartItem;
import com.ordersystem.model.Product;
import com.ordersystem.model.User;
import com.ordersystem.repository.CartItemRepository;
import com.ordersystem.repository.CartRepository;
import com.ordersystem.repository.ProductRepository;
import com.ordersystem.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;

@Service
public class CartService {

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private UserRepository userRepository;

    @Transactional
    public Cart getOrCreateCart(Long userId) {
        Optional<Cart> existingCart = cartRepository.findByUserIdWithItems(userId);
        if (existingCart.isPresent()) {
            return existingCart.get();
        }
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        
        Cart newCart = new Cart(user);
        return cartRepository.save(newCart);
    }

    @Transactional
    public Cart addItemToCart(Long userId, Long productId, Integer quantity) {
        Cart cart = getOrCreateCart(userId);
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found"));
        
        // 检查库存
        if (product.getStock() < quantity) {
            throw new IllegalArgumentException("Insufficient stock");
        }
        
        Optional<CartItem> existingItem = cartItemRepository.findByCartAndProduct(cart, product);
        if (existingItem.isPresent()) {
            // 更新数量
            CartItem item = existingItem.get();
            int newQuantity = item.getQuantity() + quantity;
            if (product.getStock() < newQuantity) {
                throw new IllegalArgumentException("Insufficient stock");
            }
            item.setQuantity(newQuantity);
            cartItemRepository.save(item);
        } else {
            // 添加新商品
            CartItem newItem = new CartItem(cart, product, quantity, product.getPrice());
            cartItemRepository.save(newItem);
        }
        
        return cartRepository.findByUserIdWithItems(userId).get();
    }

    @Transactional
    public Cart updateItemQuantity(Long userId, Long productId, Integer quantity) {
        Cart cart = getOrCreateCart(userId);
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found"));
        
        Optional<CartItem> existingItem = cartItemRepository.findByCartAndProduct(cart, product);
        if (existingItem.isPresent()) {
            CartItem item = existingItem.get();
            if (quantity <= 0) {
                // 如果数量为0或负数，移除商品
                cartItemRepository.delete(item);
            } else {
                // 检查库存
                if (product.getStock() < quantity) {
                    throw new IllegalArgumentException("Insufficient stock");
                }
                item.setQuantity(quantity);
                cartItemRepository.save(item);
            }
        }
        
        return cartRepository.findByUserIdWithItems(userId).get();
    }

    @Transactional
    public Cart removeItemFromCart(Long userId, Long productId) {
        Cart cart = getOrCreateCart(userId);
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found"));
        
        Optional<CartItem> existingItem = cartItemRepository.findByCartAndProduct(cart, product);
        existingItem.ifPresent(cartItemRepository::delete);
        
        return cartRepository.findByUserIdWithItems(userId).get();
    }

    @Transactional
    public Cart clearCart(Long userId) {
        Cart cart = getOrCreateCart(userId);
        cartItemRepository.deleteByCartId(cart.getId());
        return cartRepository.findByUserIdWithItems(userId).get();
    }

    public BigDecimal calculateCartTotal(Cart cart) {
        return cart.getItems().stream()
                .map(CartItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Cart getCartWithItems(Long userId) {
        return getOrCreateCart(userId);
    }
}