package com.ordersystem.config;

import com.ordersystem.model.Product;
import com.ordersystem.repository.ProductRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class DataInitializer {

    private final ProductRepository productRepository;

    public DataInitializer(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @PostConstruct
    public void init() {
        // Keep a tiny fallback seed only for completely empty local databases.
        // The normal initialization path is the imported SQL file.
        if (productRepository.count() == 0) {
            System.out.println("Initializing fallback product seed...");
            initProductIfNotExists("测试商品-招牌炒饭", "经典口味，适合午餐。", new BigDecimal("28.00"), "");
            initProductIfNotExists("测试商品-宫保鸡丁", "微辣爽口，配饭更佳。", new BigDecimal("32.00"), "");
            initProductIfNotExists("测试商品-红烧牛肉面", "浓香汤底，面条筋道。", new BigDecimal("36.00"), "");
            System.out.println("Fallback product seed completed.");
        } else {
            System.out.println("Product data already exists, skipping fallback seed.");
        }
    }

    private void initProductIfNotExists(String name, String description, BigDecimal price, String imageUrl) {
        if (productRepository.findByName(name).isEmpty()) {
            productRepository.save(new Product(name, description, price, imageUrl));
        }
    }
}
