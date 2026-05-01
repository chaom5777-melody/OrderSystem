package com.ordersystem.service;

import com.ordersystem.dto.ProductResponseDto;
import com.ordersystem.model.Product;
import com.ordersystem.repository.CategoryRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class ProductConverter {

    private final CategoryRepository categoryRepository;

    public ProductConverter(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public ProductResponseDto toResponseDto(Product product) {
        ProductResponseDto dto = new ProductResponseDto();
        dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setDescription(product.getDescription());
        dto.setPrice(product.getPrice());
        dto.setImageUrl(product.getImageUrl());
        dto.setIsNew(product.getIsNew());
        dto.setCategoryId(product.getCategoryId());
        dto.setStock(product.getStock());
        dto.setAverageRating(product.getAverageRating());
        dto.setCommentCount(product.getCommentCount());
        dto.setOrderCount(product.getOrderCount());

        // 加载分类名称
        if (product.getCategoryId() != null) {
            categoryRepository.findById(product.getCategoryId())
                    .ifPresent(category -> dto.setCategoryName(category.getName()));
        }

        return dto;
    }

    public List<ProductResponseDto> toResponseDtoList(List<Product> products) {
        // 批量加载分类信息，减少数据库查询
        List<Long> categoryIds = products.stream()
                .map(Product::getCategoryId)
                .filter(id -> id != null)
                .distinct()
                .collect(Collectors.toList());

        Map<Long, String> categoryNameMap = categoryRepository.findAllById(categoryIds).stream()
                .collect(Collectors.toMap(category -> category.getId(), category -> category.getName()));

        return products.stream().map(product -> {
            ProductResponseDto dto = new ProductResponseDto();
            dto.setId(product.getId());
            dto.setName(product.getName());
            dto.setDescription(product.getDescription());
            dto.setPrice(product.getPrice());
            dto.setImageUrl(product.getImageUrl());
            dto.setIsNew(product.getIsNew());
            dto.setCategoryId(product.getCategoryId());
            dto.setCategoryName(categoryNameMap.get(product.getCategoryId()));
            dto.setStock(product.getStock());
            dto.setAverageRating(product.getAverageRating());
            dto.setCommentCount(product.getCommentCount());
            dto.setOrderCount(product.getOrderCount());
            return dto;
        }).collect(Collectors.toList());
    }
}