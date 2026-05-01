package com.ordersystem.controller;

import com.ordersystem.model.Category;
import com.ordersystem.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/categories")
@Tag(name = "分类管理", description = "商品分类相关API")
public class CategoryController {
    private static final Logger logger = LoggerFactory.getLogger(CategoryController.class);
    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    @Operation(summary = "获取分类列表", description = "返回所有商品分类")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "成功获取分类列表")
    })
    public List<Category> listCategories() {
        logger.info("开始获取分类列表");
        List<Category> categories = categoryService.listAll();
        logger.info("获取分类列表成功，共 {} 条记录", categories.size());
        return categories;
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取单个分类", description = "根据ID获取分类详情")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "成功获取分类"),
            @ApiResponse(responseCode = "404", description = "分类不存在")
    })
    public ResponseEntity<Category> getCategory(
            @Parameter(description = "分类ID") @PathVariable Long id) {
        logger.info("开始获取分类，ID: {}", id);
        Category category = categoryService.findById(id);
        if (category != null) {
            logger.info("获取分类成功，ID: {}", id);
            return ResponseEntity.ok(category);
        } else {
            logger.warn("分类不存在，ID: {}", id);
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping
    @Operation(summary = "创建分类", description = "创建新分类")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "成功创建分类")
    })
    public ResponseEntity<Category> createCategory(@RequestBody Map<String, String> request) {
        String name = request.get("name");
        String description = request.get("description");
        logger.info("开始创建分类，名称: {}", name);
        Category saved = categoryService.create(name, description);
        logger.info("创建分类成功，ID: {}", saved.getId());
        return ResponseEntity.ok(saved);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新分类", description = "根据ID更新分类信息")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "成功更新分类"),
            @ApiResponse(responseCode = "404", description = "分类不存在")
    })
    public ResponseEntity<Category> updateCategory(
            @Parameter(description = "分类ID") @PathVariable Long id,
            @RequestBody Map<String, String> request) {
        String name = request.get("name");
        String description = request.get("description");
        logger.info("开始更新分类，ID: {}, 名称: {}", id, name);
        Category updated = categoryService.update(id, name, description);
        if (updated != null) {
            logger.info("更新分类成功，ID: {}", id);
            return ResponseEntity.ok(updated);
        } else {
            logger.warn("分类不存在，ID: {}", id);
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除分类", description = "根据ID删除分类")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "成功删除分类")
    })
    public ResponseEntity<Void> deleteCategory(
            @Parameter(description = "分类ID") @PathVariable Long id) {
        logger.info("开始删除分类，ID: {}", id);
        categoryService.delete(id);
        logger.info("删除分类成功，ID: {}", id);
        return ResponseEntity.noContent().build();
    }
}