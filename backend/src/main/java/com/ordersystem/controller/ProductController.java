package com.ordersystem.controller;

import com.ordersystem.dto.ProductDto;
import com.ordersystem.dto.ProductResponseDto;
import com.ordersystem.model.Product;
import com.ordersystem.service.ProductConverter;
import com.ordersystem.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/products")
@Validated
@Tag(name = "Product", description = "Product query and management APIs")
public class ProductController {

    private static final Logger logger = LoggerFactory.getLogger(ProductController.class);

    private final ProductService productService;
    private final ProductConverter productConverter;

    public ProductController(ProductService productService, ProductConverter productConverter) {
        this.productService = productService;
        this.productConverter = productConverter;
    }

    @GetMapping
    @Operation(summary = "List products", description = "Returns products with optional filters and optional pagination")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Products fetched successfully")
    })
    public Map<String, Object> listProducts(
            @Parameter(description = "Whether the product is new") @RequestParam(value = "isNew", required = false) Boolean isNew,
            @Parameter(description = "Category id") @RequestParam(value = "categoryId", required = false) Long categoryId,
            @Parameter(description = "Search keyword") @RequestParam(value = "keyword", required = false) String keyword,
            @Parameter(description = "Page number") @RequestParam(value = "page", required = false) Integer page,
            @Parameter(description = "Page size") @RequestParam(value = "pageSize", required = false) Integer pageSize) {
        logger.info("Listing products, isNew: {}, categoryId: {}, keyword: {}, page: {}, pageSize: {}",
                isNew, categoryId, keyword, page, pageSize);

        List<Product> products;
        if (keyword != null && !keyword.isEmpty()) {
            products = productService.searchByKeyword(keyword);
        } else if (categoryId != null) {
            products = Boolean.TRUE.equals(isNew)
                    ? productService.listNewByCategory(categoryId)
                    : productService.listByCategory(categoryId);
        } else if (isNew != null) {
            products = productService.listByIsNew(isNew);
        } else {
            products = productService.listAll();
        }

        int total = products.size();
        List<Product> result = products;

        if (page != null && pageSize != null) {
            int safePage = Math.max(page, 1);
            int safePageSize = Math.max(pageSize, 1);
            int start = Math.min((safePage - 1) * safePageSize, total);
            int end = Math.min(start + safePageSize, total);
            result = products.subList(start, end);
            logger.info("Returning paged products, total: {}, page: {}, pageSize: {}, returned: {}",
                    total, safePage, safePageSize, result.size());
        } else {
            logger.info("Returning all products without pagination, total: {}", total);
        }

        Map<String, Object> response = new HashMap<>();
        response.put("total", total);
        response.put("data", productConverter.toResponseDtoList(result));
        return response;
    }

    @PutMapping("/{id}/stock")
    @Operation(summary = "Update product stock", description = "Updates stock by product id")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Stock updated successfully"),
            @ApiResponse(responseCode = "400", description = "Stock update failed"),
            @ApiResponse(responseCode = "404", description = "Product not found")
    })
    public ResponseEntity<?> updateStock(
            @Parameter(description = "Product id") @PathVariable Long id,
            @RequestBody Map<String, Integer> request) {
        Integer quantity = request.get("quantity");
        logger.info("Updating stock, productId: {}, quantity: {}", id, quantity);
        boolean success = productService.updateStock(id, quantity);
        if (success) {
            return ResponseEntity.ok().body(Map.of("message", "Stock updated successfully"));
        }
        return ResponseEntity.badRequest().body(Map.of("error", "Stock update failed"));
    }

    @GetMapping("/new")
    @Operation(summary = "List new products", description = "Returns products marked as new")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "New products fetched successfully")
    })
    public List<ProductResponseDto> listNewProducts() {
        List<Product> products = productService.listNew();
        return productConverter.toResponseDtoList(products);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get product detail", description = "Returns a product by id")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Product fetched successfully"),
            @ApiResponse(responseCode = "404", description = "Product not found")
    })
    public ResponseEntity<ProductResponseDto> getProduct(
            @Parameter(description = "Product id") @PathVariable Long id) {
        Product product = productService.findById(id);
        if (product != null) {
            return ResponseEntity.ok(productConverter.toResponseDto(product));
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping
    @Operation(summary = "Create product", description = "Creates a new product")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Product created successfully")
    })
    public ResponseEntity<ProductResponseDto> createProduct(@Valid @RequestBody ProductDto dto) {
        Product saved = productService.create(dto);
        return ResponseEntity.ok(productConverter.toResponseDto(saved));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update product", description = "Updates a product by id")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Product updated successfully"),
            @ApiResponse(responseCode = "404", description = "Product not found")
    })
    public ResponseEntity<ProductResponseDto> updateProduct(
            @Parameter(description = "Product id") @PathVariable Long id,
            @Valid @RequestBody ProductDto dto) {
        Product updated = productService.update(id, dto);
        if (updated != null) {
            return ResponseEntity.ok(productConverter.toResponseDto(updated));
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete product", description = "Deletes a product by id")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Product deleted successfully")
    })
    public ResponseEntity<Void> deleteProduct(
            @Parameter(description = "Product id") @PathVariable Long id) {
        productService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/duplicates")
    @Operation(summary = "List duplicate products", description = "Returns duplicated product names")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Duplicate products fetched successfully")
    })
    public ResponseEntity<List<Map<String, Object>>> getDuplicateProducts() {
        List<Map<String, Object>> duplicates = productService.findDuplicateProductsInfo();
        return ResponseEntity.ok(duplicates);
    }

    @DeleteMapping("/duplicates")
    @Operation(summary = "Delete duplicate products", description = "Deletes duplicate products and keeps the lowest id")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Duplicate products deleted successfully")
    })
    public ResponseEntity<Map<String, Object>> removeDuplicateProducts() {
        Map<String, Object> result = productService.removeDuplicateProducts();
        return ResponseEntity.ok(result);
    }
}
