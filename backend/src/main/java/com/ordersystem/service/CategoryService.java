package com.ordersystem.service;

import com.ordersystem.model.Category;
import com.ordersystem.repository.CategoryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CategoryService {
    private static final Logger logger = LoggerFactory.getLogger(CategoryService.class);
    private final CategoryRepository repository;

    public CategoryService(CategoryRepository repository) {
        this.repository = repository;
    }

    @Cacheable(value = "categories", key = "'all'")
    public List<Category> listAll() {
        logger.info("查询所有分类");
        return repository.findAll();
    }

    @Cacheable(value = "categories", key = "#id")
    public Category findById(Long id) {
        logger.info("根据ID查询分类: {}", id);
        return repository.findById(id).orElse(null);
    }

    @CacheEvict(value = "categories", allEntries = true)
    public Category create(String name, String description) {
        logger.info("创建分类: {}", name);
        Category category = new Category();
        category.setName(name);
        category.setDescription(description);
        return repository.save(category);
    }

    @CacheEvict(value = "categories", allEntries = true)
    public Category update(Long id, String name, String description) {
        logger.info("更新分类: {} - {}", id, name);
        return repository.findById(id).map(category -> {
            category.setName(name);
            category.setDescription(description);
            return repository.save(category);
        }).orElse(null);
    }

    @CacheEvict(value = "categories", allEntries = true)
    public void delete(Long id) {
        logger.info("删除分类: {}", id);
        repository.deleteById(id);
    }

    public Optional<Category> findByName(String name) {
        logger.info("根据名称查询分类: {}", name);
        return repository.findByName(name);
    }
}