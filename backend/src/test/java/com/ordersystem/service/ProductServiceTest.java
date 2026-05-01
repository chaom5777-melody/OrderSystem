package com.ordersystem.service;

import com.ordersystem.dto.ProductDto;
import com.ordersystem.model.Product;
import com.ordersystem.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private ElasticSearchService elasticSearchService;

    private ProductService productService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        productService = new ProductService(productRepository, Optional.of(elasticSearchService));
    }

    @Test
    void testListAll() {
        List<Product> products = new ArrayList<>();
        Product product1 = new Product("商品1", "描述1", new BigDecimal("100.0"), "url1");
        product1.setId(1L);
        product1.setIsNew(true);
        Product product2 = new Product("商品2", "描述2", new BigDecimal("200.0"), "url2");
        product2.setId(2L);
        product2.setIsNew(false);
        products.add(product1);
        products.add(product2);

        when(productRepository.findAll()).thenReturn(products);

        List<Product> result = productService.listAll();

        assertNotNull(result);
        assertEquals(2, result.size());
        verify(productRepository, times(1)).findAll();
    }

    @Test
    void testFindById_existingProduct() {
        Long productId = 1L;
        Product product = new Product("商品1", "描述1", new BigDecimal("100.0"), "url1");
        product.setId(productId);
        product.setIsNew(true);

        when(productRepository.findById(productId)).thenReturn(Optional.of(product));

        Product result = productService.findById(productId);

        assertNotNull(result);
        assertEquals(productId, result.getId());
        assertEquals("商品1", result.getName());
        verify(productRepository, times(1)).findById(productId);
    }

    @Test
    void testFindById_nonExistingProduct() {
        Long productId = 1L;

        when(productRepository.findById(productId)).thenReturn(Optional.empty());

        Product result = productService.findById(productId);

        assertNull(result);
        verify(productRepository, times(1)).findById(productId);
    }

    @Test
    void testCreate() {
        ProductDto dto = new ProductDto();
        dto.setName("商品1");
        dto.setDescription("描述1");
        dto.setPrice(new BigDecimal("100.0"));
        dto.setImageUrl("url1");
        dto.setIsNew(true);

        Product product = new Product("商品1", "描述1", new BigDecimal("100.0"), "url1");
        product.setId(1L);
        product.setIsNew(true);

        when(productRepository.findByName(dto.getName())).thenReturn(List.of());
        when(productRepository.save(any(Product.class))).thenReturn(product);

        Product result = productService.create(dto);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("商品1", result.getName());
        verify(productRepository, times(1)).findByName(dto.getName());
        verify(productRepository, times(1)).save(any(Product.class));
    }

    @Test
    void testUpdate_existingProduct() {
        Long productId = 1L;
        ProductDto dto = new ProductDto();
        dto.setName("更新商品");
        dto.setDescription("更新描述");
        dto.setPrice(new BigDecimal("150.0"));
        dto.setImageUrl("url2");
        dto.setIsNew(false);

        Product existingProduct = new Product("商品1", "描述1", new BigDecimal("100.0"), "url1");
        existingProduct.setId(productId);
        existingProduct.setIsNew(true);

        Product updatedProduct = new Product("更新商品", "更新描述", new BigDecimal("150.0"), "url2");
        updatedProduct.setId(productId);
        updatedProduct.setIsNew(false);

        when(productRepository.findById(productId)).thenReturn(Optional.of(existingProduct));
        when(productRepository.save(any(Product.class))).thenReturn(updatedProduct);

        Product result = productService.update(productId, dto);

        assertNotNull(result);
        assertEquals(productId, result.getId());
        assertEquals("更新商品", result.getName());
        verify(productRepository, times(1)).findById(productId);
        verify(productRepository, times(1)).save(any(Product.class));
    }

    @Test
    void testUpdate_nonExistingProduct() {
        Long productId = 1L;
        ProductDto dto = new ProductDto();
        dto.setName("更新商品");

        when(productRepository.findById(productId)).thenReturn(Optional.empty());

        Product result = productService.update(productId, dto);

        assertNull(result);
        verify(productRepository, times(1)).findById(productId);
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void testListNew() {
        List<Product> newProducts = new ArrayList<>();
        Product product1 = new Product("新品1", "描述1", new BigDecimal("100.0"), "url1");
        product1.setId(1L);
        product1.setIsNew(true);
        newProducts.add(product1);

        when(productRepository.findNewProducts()).thenReturn(newProducts);

        List<Product> result = productService.listNew();

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(productRepository, times(1)).findNewProducts();
    }

    @Test
    void testListByIsNew_true() {
        List<Product> newProducts = new ArrayList<>();
        Product product1 = new Product("新品1", "描述1", new BigDecimal("100.0"), "url1");
        product1.setId(1L);
        product1.setIsNew(true);
        newProducts.add(product1);

        when(productRepository.findByIsNewTrue()).thenReturn(newProducts);

        List<Product> result = productService.listByIsNew(true);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(productRepository, times(1)).findByIsNewTrue();
    }

    @Test
    void testDelete() {
        Long productId = 1L;

        productService.delete(productId);

        verify(productRepository, times(1)).deleteById(productId);
    }

    @Test
    void testListByCategory() {
        Long categoryId = 1L;
        List<Product> products = new ArrayList<>();
        Product product1 = new Product("商品1", "描述1", new BigDecimal("100.0"), "url1", null, 10);
        product1.setId(1L);
        product1.setIsNew(true);
        product1.setCategoryId(categoryId);
        products.add(product1);

        when(productRepository.findByCategoryId(categoryId)).thenReturn(products);

        List<Product> result = productService.listByCategory(categoryId);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(productRepository, times(1)).findByCategoryId(categoryId);
    }

    @Test
    void testListNewByCategory() {
        Long categoryId = 1L;
        List<Product> newProducts = new ArrayList<>();
        Product product1 = new Product("新品1", "描述1", new BigDecimal("100.0"), "url1", null, 10);
        product1.setId(1L);
        product1.setIsNew(true);
        product1.setCategoryId(categoryId);
        newProducts.add(product1);

        when(productRepository.findByCategoryIdAndIsNewTrue(categoryId)).thenReturn(newProducts);

        List<Product> result = productService.listNewByCategory(categoryId);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(productRepository, times(1)).findByCategoryIdAndIsNewTrue(categoryId);
    }

    @Test
    void testSearchByKeyword() {
        String keyword = "测试";
        List<Product> products = new ArrayList<>();
        Product product1 = new Product("测试商品", "描述1", new BigDecimal("100.0"), "url1", null, 10);
        product1.setId(1L);
        product1.setIsNew(true);
        products.add(product1);

        when(productRepository.findByKeyword(keyword)).thenReturn(products);

        List<Product> result = productService.searchByKeyword(keyword);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(productRepository, times(1)).findByKeyword(keyword);
    }

    @Test
    void testUpdateStock() {
        Long productId = 1L;
        int quantity = 5;
        Product product = new Product("商品1", "描述1", new BigDecimal("100.0"), "url1", null, 10);
        product.setId(productId);
        product.setIsNew(true);

        when(productRepository.findById(productId)).thenReturn(Optional.of(product));
        when(productRepository.save(any(Product.class))).thenReturn(product);

        boolean result = productService.updateStock(productId, quantity);

        assertTrue(result);
        verify(productRepository, times(1)).findById(productId);
        verify(productRepository, times(1)).save(any(Product.class));
    }
}
