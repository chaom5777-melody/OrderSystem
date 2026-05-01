package com.ordersystem.controller;

import com.ordersystem.dto.ProductDto;
import com.ordersystem.dto.ProductResponseDto;
import com.ordersystem.model.Product;
import com.ordersystem.service.ProductConverter;
import com.ordersystem.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ProductControllerTest {

    @Mock
    private ProductService productService;

    @Mock
    private ProductConverter productConverter;

    @InjectMocks
    private ProductController productController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(productController).build();
    }

    @Test
    void testListAll() throws Exception {
        List<Product> products = new ArrayList<>();
        Product product1 = new Product();
        product1.setId(1L);
        product1.setName("商品1");
        product1.setDescription("描述1");
        product1.setPrice(new BigDecimal("100.0"));
        product1.setImageUrl("url1");
        product1.setIsNew(true);
        Product product2 = new Product();
        product2.setId(2L);
        product2.setName("商品2");
        product2.setDescription("描述2");
        product2.setPrice(new BigDecimal("200.0"));
        product2.setImageUrl("url2");
        product2.setIsNew(false);
        products.add(product1);
        products.add(product2);

        List<ProductResponseDto> responseDtos = new ArrayList<>();
        ProductResponseDto dto1 = new ProductResponseDto();
        dto1.setId(1L);
        dto1.setName("商品1");
        ProductResponseDto dto2 = new ProductResponseDto();
        dto2.setId(2L);
        dto2.setName("商品2");
        responseDtos.add(dto1);
        responseDtos.add(dto2);

        when(productService.listAll()).thenReturn(products);
        when(productConverter.toResponseDtoList(products)).thenReturn(responseDtos);

        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(2))
                .andExpect(jsonPath("$.data.length()").value(2))
                .andExpect(jsonPath("$.data[0].id").value(1))
                .andExpect(jsonPath("$.data[0].name").value("商品1"))
                .andExpect(jsonPath("$.data[1].id").value(2))
                .andExpect(jsonPath("$.data[1].name").value("商品2"));

        verify(productService, times(1)).listAll();
        verify(productConverter, times(1)).toResponseDtoList(products);
    }

    @Test
    void testListNew() throws Exception {
        List<Product> newProducts = new ArrayList<>();
        Product product1 = new Product();
        product1.setId(1L);
        product1.setName("新品1");
        product1.setDescription("描述1");
        product1.setPrice(new BigDecimal("100.0"));
        product1.setImageUrl("url1");
        product1.setIsNew(true);
        newProducts.add(product1);

        List<ProductResponseDto> responseDtos = new ArrayList<>();
        ProductResponseDto dto1 = new ProductResponseDto();
        dto1.setId(1L);
        dto1.setName("新品1");
        responseDtos.add(dto1);

        when(productService.listNew()).thenReturn(newProducts);
        when(productConverter.toResponseDtoList(newProducts)).thenReturn(responseDtos);

        mockMvc.perform(get("/api/products/new"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("新品1"));

        verify(productService, times(1)).listNew();
        verify(productConverter, times(1)).toResponseDtoList(newProducts);
    }

    @Test
    void testCreate() throws Exception {
        Product product = new Product();
        product.setId(1L);
        product.setName("商品1");
        product.setDescription("描述1");
        product.setPrice(new BigDecimal("100.0"));
        product.setImageUrl("url1");
        product.setIsNew(true);

        ProductResponseDto responseDto = new ProductResponseDto();
        responseDto.setId(1L);
        responseDto.setName("商品1");

        when(productService.create(any(ProductDto.class))).thenReturn(product);
        when(productConverter.toResponseDto(product)).thenReturn(responseDto);

        mockMvc.perform(post("/api/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"商品1\",\"description\":\"描述1\",\"price\":100.0,\"imageUrl\":\"url1\",\"isNew\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("商品1"));

        verify(productService, times(1)).create(any(ProductDto.class));
        verify(productConverter, times(1)).toResponseDto(product);
    }

    @Test
    void testUpdate() throws Exception {
        Long productId = 1L;
        Product product = new Product();
        product.setId(productId);
        product.setName("更新商品");
        product.setDescription("更新描述");
        product.setPrice(new BigDecimal("150.0"));
        product.setImageUrl("url2");
        product.setIsNew(false);

        ProductResponseDto responseDto = new ProductResponseDto();
        responseDto.setId(productId);
        responseDto.setName("更新商品");

        when(productService.update(eq(productId), any(ProductDto.class))).thenReturn(product);
        when(productConverter.toResponseDto(product)).thenReturn(responseDto);

        mockMvc.perform(put("/api/products/{id}", productId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"更新商品\",\"description\":\"更新描述\",\"price\":150.0,\"imageUrl\":\"url2\",\"isNew\":false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(productId))
                .andExpect(jsonPath("$.name").value("更新商品"));

        verify(productService, times(1)).update(eq(productId), any(ProductDto.class));
        verify(productConverter, times(1)).toResponseDto(product);
    }

    @Test
    void testDelete() throws Exception {
        Long productId = 1L;

        mockMvc.perform(delete("/api/products/{id}", productId))
                .andExpect(status().isNoContent());

        verify(productService, times(1)).delete(productId);
    }
}
