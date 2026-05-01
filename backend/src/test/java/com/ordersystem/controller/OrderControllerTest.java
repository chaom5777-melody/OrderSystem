package com.ordersystem.controller;

import com.ordersystem.dto.OrderRequest;
import com.ordersystem.dto.OrderStatusDto;
import com.ordersystem.model.Order;
import com.ordersystem.model.OrderStatus;
import com.ordersystem.service.OrderService;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class OrderControllerTest {

    @Mock
    private OrderService orderService;

    @InjectMocks
    private OrderController orderController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(orderController).build();
    }

    @Test
    void testListAll() throws Exception {
        List<Order> orders = new ArrayList<>();
        Order order1 = new Order("[{\"name\":\"商品1\",\"quantity\":1,\"price\":100.0}]", new BigDecimal("100.0"),
                OrderStatus.PENDING);
        order1.setId(1L);
        Order order2 = new Order("[{\"name\":\"商品2\",\"quantity\":2,\"price\":50.0}]", new BigDecimal("100.0"),
                OrderStatus.COMPLETED);
        order2.setId(2L);
        orders.add(order1);
        orders.add(order2);

        when(orderService.listAll()).thenReturn(orders);

        mockMvc.perform(get("/api/orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(2))
                .andExpect(jsonPath("$[0].status").value(OrderStatus.COMPLETED.name()));

        verify(orderService, times(1)).listAll();
    }

    @Test
    void testCreate() throws Exception {
        Order order = new Order("[{\"name\":\"商品1\",\"quantity\":1,\"price\":100.0}]", new BigDecimal("100.0"),
                OrderStatus.PENDING);
        order.setId(1L);

        when(orderService.create(any(OrderRequest.class))).thenReturn(order);

        mockMvc.perform(post("/api/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"items\":[{\"name\":\"商品1\",\"quantity\":1,\"price\":100.0}],\"totalPrice\":100.0}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.status").value(OrderStatus.PENDING.name()));

        verify(orderService, times(1)).create(any(OrderRequest.class));
    }

    @Test
    void testUpdateStatus() throws Exception {
        Long orderId = 1L;
        OrderStatusDto statusDto = new OrderStatusDto();
        statusDto.setStatus(OrderStatus.COMPLETED.name());

        Order order = new Order("[{\"name\":\"商品1\",\"quantity\":1,\"price\":100.0}]", new BigDecimal("100.0"),
                OrderStatus.COMPLETED);
        order.setId(orderId);

        when(orderService.updateStatus(eq(orderId), any(OrderStatusDto.class))).thenReturn(order);

        mockMvc.perform(put("/api/orders/{id}/status", orderId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\":\"COMPLETED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(orderId))
                .andExpect(jsonPath("$.status").value(OrderStatus.COMPLETED.name()));

        verify(orderService, times(1)).updateStatus(eq(orderId), any(OrderStatusDto.class));
    }

    @Test
    void testExportCsv() throws Exception {
        String csvContent = "订单ID,商品,总价,状态\n1,商品1,100.0,PENDING\n";

        when(orderService.exportOrdersCsv(null, null)).thenReturn(csvContent);

        mockMvc.perform(get("/api/orders/export"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("订单ID,商品,总价,状态")));

        verify(orderService, times(1)).exportOrdersCsv(null, null);
    }

    @Test
    void testExportExcel() throws Exception {
        byte[] excelContent = "Excel content".getBytes();

        when(orderService.exportOrdersExcel(null, null, null, null, null)).thenReturn(excelContent);

        mockMvc.perform(get("/api/orders/export/excel"))
                .andExpect(status().isOk())
                .andExpect(result -> {
                    byte[] response = result.getResponse().getContentAsByteArray();
                    org.junit.jupiter.api.Assertions.assertTrue(response.length > 0);
                });

        verify(orderService, times(1)).exportOrdersExcel(null, null, null, null, null);
    }
}
