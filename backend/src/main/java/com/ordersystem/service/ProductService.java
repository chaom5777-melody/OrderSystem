package com.ordersystem.service;

import com.ordersystem.dto.ProductDto;
import com.ordersystem.model.Category;
import com.ordersystem.model.Product;
import com.ordersystem.repository.ProductRepository;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
public class ProductService {

    private static final Logger logger = LoggerFactory.getLogger(ProductService.class);
    private static final String UPLOADS_SEGMENT = "/uploads/";

    private final ProductRepository repository;
    private final Optional<ElasticSearchService> elasticSearchService;

    public ProductService(ProductRepository repository, Optional<ElasticSearchService> elasticSearchService) {
        this.repository = repository;
        this.elasticSearchService = elasticSearchService;
    }

    @Cacheable(value = "products", key = "'all'")
    public List<Product> listAll() {
        logger.info("Listing all products");
        return repository.findAll();
    }

    @Cacheable(value = "products", key = "#id")
    public Product findById(Long id) {
        logger.info("Finding product by id: {}", id);
        return repository.findById(id).orElse(null);
    }

    @CacheEvict(value = "products", allEntries = true)
    public Product create(ProductDto dto) {
        logger.info("Creating product: {}", dto.getName());

        List<Product> existingProducts = repository.findByName(dto.getName());
        if (!existingProducts.isEmpty()) {
            logger.warn("Product name already exists: {}", dto.getName());
            throw new IllegalArgumentException("Product name already exists: " + dto.getName());
        }

        boolean isNew = dto.isNew() != null ? dto.isNew() : false;
        Category category = null;
        if (dto.getCategoryId() != null) {
            category = new Category();
            category.setId(dto.getCategoryId());
        }

        Product product = new Product(
                dto.getName(),
                dto.getDescription(),
                dto.getPrice(),
                normalizeImageUrl(dto.getImageUrl()),
                isNew,
                category,
                dto.getStock());
        product.setCategoryId(dto.getCategoryId());

        Product savedProduct = repository.save(product);
        elasticSearchService.ifPresent(service -> service.indexProduct(savedProduct));
        return savedProduct;
    }

    @CacheEvict(value = "products", allEntries = true)
    public Product update(Long id, ProductDto dto) {
        logger.info("Updating product: {} - {}, imageUrl: {}", id, dto.getName(), dto.getImageUrl());
        return repository.findById(id).map(product -> {
            product.setName(dto.getName());
            product.setDescription(dto.getDescription());
            product.setPrice(dto.getPrice());
            product.setImageUrl(normalizeImageUrl(dto.getImageUrl()));
            product.setIsNew(dto.isNew());
            product.setCategoryId(dto.getCategoryId());

            if (dto.getCategoryId() != null) {
                Category category = new Category();
                category.setId(dto.getCategoryId());
                product.setCategory(category);
            }

            if (dto.getStock() != null) {
                product.setStock(dto.getStock());
            }

            Product updatedProduct = repository.save(product);
            logger.info("Product updated successfully, id: {}, imageUrl: {}", id, updatedProduct.getImageUrl());
            elasticSearchService.ifPresent(service -> service.updateProductIndex(updatedProduct));
            return updatedProduct;
        }).orElse(null);
    }

    @Cacheable(value = "products", key = "'new'")
    public List<Product> listNew() {
        logger.info("Listing new products");
        return repository.findNewProducts();
    }

    @Cacheable(value = "products", key = "'isNew:' + #isNew")
    public List<Product> listByIsNew(Boolean isNew) {
        logger.info("Listing products by new flag: {}", isNew);
        return Boolean.TRUE.equals(isNew) ? repository.findByIsNewTrue() : repository.findByIsNewFalse();
    }

    @Cacheable(value = "products", key = "'category:' + #categoryId")
    public List<Product> listByCategory(Long categoryId) {
        logger.info("Listing products by category: {}", categoryId);
        return repository.findByCategoryId(categoryId);
    }

    @Cacheable(value = "products", key = "'category:new:' + #categoryId")
    public List<Product> listNewByCategory(Long categoryId) {
        logger.info("Listing new products by category: {}", categoryId);
        return repository.findByCategoryIdAndIsNewTrue(categoryId);
    }

    @Cacheable(value = "products", key = "'keyword:' + #keyword")
    public List<Product> searchByKeyword(String keyword) {
        logger.info("Searching products by keyword: {}", keyword);
        return repository.findByKeyword(keyword);
    }

    @CacheEvict(value = "products", allEntries = true)
    public boolean updateStock(Long productId, int quantity) {
        logger.info("Updating stock, productId: {}, quantity: {}", productId, quantity);
        return repository.findById(productId).map(product -> {
            int currentStock = product.getStock();
            int newStock = currentStock + quantity;
            if (newStock < 0) {
                logger.warn("Insufficient stock, productId: {}, currentStock: {}, quantity: {}",
                        productId, currentStock, quantity);
                return false;
            }

            product.setStock(newStock);
            repository.save(product);
            logger.info("Stock updated successfully, productId: {}, newStock: {}", productId, newStock);
            return true;
        }).orElse(false);
    }

    @CacheEvict(value = "products", allEntries = true)
    public void incrementOrderCount(Long productId, int quantity) {
        logger.info("Incrementing order count, productId: {}, quantity: {}", productId, quantity);
        repository.findById(productId).ifPresent(product -> {
            int currentCount = product.getOrderCount();
            product.setOrderCount(currentCount + quantity);
            repository.save(product);
            logger.info("Order count updated successfully, productId: {}, orderCount: {}",
                    productId, product.getOrderCount());
        });
    }

    @CacheEvict(value = "products", allEntries = true)
    public void delete(Long id) {
        logger.info("Deleting product: {}", id);
        repository.deleteById(id);
        elasticSearchService.ifPresent(service -> service.deleteProductIndex(id));
    }

    public Map<String, Object> removeDuplicateProducts() {
        logger.info("Removing duplicate products");
        List<Product> duplicates = repository.findDuplicateProducts();
        int deletedCount = 0;

        for (Product product : duplicates) {
            repository.delete(product);
            elasticSearchService.ifPresent(service -> service.deleteProductIndex(product.getId()));
            deletedCount++;
        }

        logger.info("Duplicate products removed: {}", deletedCount);
        return Map.of(
                "deletedCount", deletedCount,
                "message", "Successfully deleted " + deletedCount + " duplicate products");
    }

    public List<Map<String, Object>> findDuplicateProductsInfo() {
        logger.info("Finding duplicate products info");
        List<Object[]> duplicates = repository.findProductNameDuplicates();
        return duplicates.stream().map(row -> Map.of(
                "name", row[0],
                "count", row[1])).toList();
    }

    private String normalizeImageUrl(String imageUrl) {
        if (imageUrl == null || imageUrl.isBlank()) {
            return null;
        }

        String normalized = imageUrl.trim().replace("\\", "/");
        if (normalized.startsWith("http://") || normalized.startsWith("https://")) {
            return normalized;
        }

        int uploadsIndex = normalized.indexOf(UPLOADS_SEGMENT);
        if (uploadsIndex >= 0) {
            return normalized.substring(uploadsIndex);
        }

        if (normalized.startsWith("uploads/")) {
            return "/" + normalized;
        }

        return normalized;
    }
}
