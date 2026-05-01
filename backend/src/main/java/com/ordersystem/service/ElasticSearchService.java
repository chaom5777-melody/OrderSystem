package com.ordersystem.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import com.ordersystem.model.Product;
import com.ordersystem.model.elasticsearch.ProductIndex;
import com.ordersystem.repository.elasticsearch.ProductIndexRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
@ConditionalOnProperty(name = "ordersystem.search.elasticsearch.enabled", havingValue = "true")
public class ElasticSearchService {

    private static final Logger logger = LoggerFactory.getLogger(ElasticSearchService.class);
    private final ProductIndexRepository productIndexRepository;

    public ElasticSearchService(ProductIndexRepository productIndexRepository) {
        this.productIndexRepository = productIndexRepository;
    }

    public void indexProduct(Product product) {
        logger.info("索引商品，ID: {}", product.getId());
        ProductIndex productIndex = convertToProductIndex(product);
        productIndexRepository.save(productIndex);
    }

    public void indexProducts(List<Product> products) {
        logger.info("批量索引商品，数量: {}", products.size());
        List<ProductIndex> productIndices = products.stream()
                .map(this::convertToProductIndex)
                .collect(Collectors.toList());
        productIndexRepository.saveAll(productIndices);
    }

    public void updateProductIndex(Product product) {
        logger.info("更新商品索引，ID: {}", product.getId());
        ProductIndex productIndex = convertToProductIndex(product);
        productIndexRepository.save(productIndex);
    }

    public void deleteProductIndex(Long productId) {
        logger.info("删除商品索引，ID: {}", productId);
        productIndexRepository.deleteById(productId);
    }

    public List<ProductIndex> searchProducts(String keyword) {
        logger.info("搜索商品，关键词: {}", keyword);
        return productIndexRepository.findByNameOrDescriptionContaining(keyword, keyword);
    }

    public List<ProductIndex> searchProductsByCategory(String category) {
        logger.info("按分类搜索商品，分类: {}", category);
        return productIndexRepository.findByCategory(category);
    }

    public List<ProductIndex> searchProductsByPriceRange(double minPrice, double maxPrice) {
        logger.info("按价格范围搜索商品，价格范围: {}-{}", minPrice, maxPrice);
        return productIndexRepository.findByPriceBetween(minPrice, maxPrice);
    }

    private ProductIndex convertToProductIndex(Product product) {
        ProductIndex productIndex = new ProductIndex();
        productIndex.setId(product.getId());
        productIndex.setName(product.getName());
        productIndex.setDescription(product.getDescription());
        productIndex.setPrice(product.getPrice().doubleValue());
        productIndex.setStock(product.getStock());
        productIndex.setCategory(product.getCategory() != null ? product.getCategory().getName() : "");
        productIndex.setAvailable(product.getStock() > 0);
        return productIndex;
    }
}
