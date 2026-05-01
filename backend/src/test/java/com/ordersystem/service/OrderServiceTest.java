package com.ordersystem.service;

import com.ordersystem.dto.OrderItemDto;
import com.ordersystem.dto.OrderRequest;
import com.ordersystem.dto.OrderStatusDto;
import com.ordersystem.model.Order;
import com.ordersystem.model.OrderStatus;
import com.ordersystem.repository.OrderRepository;
import com.ordersystem.service.RabbitMQSender;
import com.ordersystem.websocket.OrderWebSocketHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.*;

class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderWebSocketHandler webSocketHandler;

    @Mock
    private RabbitMQSender rabbitMQSender;

    @InjectMocks
    private OrderService orderService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testListAll() {
        // 准备测试数据
        List<Order> orders = new ArrayList<>();
        Order order1 = new Order("[{\"name\":\"商品1\",\"quantity\":1,\"price\":100.0}]", new BigDecimal("100.0"),
                OrderStatus.PENDING);
        order1.setId(1L);
        Order order2 = new Order("[{\"name\":\"商品2\",\"quantity\":2,\"price\":50.0}]", new BigDecimal("100.0"),
                OrderStatus.COMPLETED);
        order2.setId(2L);
        orders.add(order1);
        orders.add(order2);

        // 模拟行为
        when(orderRepository.findAll()).thenReturn(orders);

        // 执行测试
        List<Order> result = orderService.listAll();

        // 验证结果
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(orderRepository, times(1)).findAll();
    }

    @Test
    void testCreate() {
        // 准备测试数据
        OrderRequest request = new OrderRequest();
        List<OrderItemDto> items = new ArrayList<>();
        OrderItemDto item = new OrderItemDto();
        item.setName("商品1");
        item.setQuantity(1);
        item.setPrice(new BigDecimal("100.0"));
        items.add(item);
        request.setItems(items);
        request.setTotalPrice(new BigDecimal("100.0"));

        Order order = new Order("[{\"name\":\"商品1\",\"quantity\":1,\"price\":100.0}]", new BigDecimal("100.0"),
                OrderStatus.PENDING);
        order.setId(1L);

        // 模拟行为
        when(orderRepository.save(any(Order.class))).thenReturn(order);

        // 执行测试
        Order result = orderService.create(request);

        // 验证结果
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals(OrderStatus.PENDING, result.getStatus());
        verify(orderRepository, times(1)).save(any(Order.class));
        verify(webSocketHandler, times(1)).broadcastOrderUpdate(anyLong(), anyString(), anyString());
    }

    @Test
    void testFindById_existingOrder() {
        // 准备测试数据
        Long orderId = 1L;
        Order order = new Order("[{\"name\":\"商品1\",\"quantity\":1,\"price\":100.0}]", new BigDecimal("100.0"),
                OrderStatus.PENDING);
        order.setId(orderId);

        // 模拟行为
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));

        // 执行测试
        Order result = orderService.findById(orderId);

        // 验证结果
        assertNotNull(result);
        assertEquals(orderId, result.getId());
        verify(orderRepository, times(1)).findById(orderId);
    }

    @Test
    void testFindById_nonExistingOrder() {
        // 准备测试数据
        Long orderId = 1L;

        // 模拟行为
        when(orderRepository.findById(orderId)).thenReturn(Optional.empty());

        // 执行测试
        Order result = orderService.findById(orderId);

        // 验证结果
        assertNull(result);
        verify(orderRepository, times(1)).findById(orderId);
    }

    @Test
    void testUpdateStatus_existingOrder() {
        // 准备测试数据
        Long orderId = 1L;
        OrderStatusDto statusDto = new OrderStatusDto();
        statusDto.setStatus(OrderStatus.COMPLETED.name());

        Order existingOrder = new Order("[{\"name\":\"商品1\",\"quantity\":1,\"price\":100.0}]", new BigDecimal("100.0"),
                OrderStatus.PENDING);
        existingOrder.setId(orderId);

        Order updatedOrder = new Order("[{\"name\":\"商品1\",\"quantity\":1,\"price\":100.0}]", new BigDecimal("100.0"),
                OrderStatus.COMPLETED);
        updatedOrder.setId(orderId);

        // 模拟行为
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(existingOrder));
        when(orderRepository.save(any(Order.class))).thenReturn(updatedOrder);

        // 执行测试
        Order result = orderService.updateStatus(orderId, statusDto);

        // 验证结果
        assertNotNull(result);
        assertEquals(orderId, result.getId());
        assertEquals(OrderStatus.COMPLETED, result.getStatus());
        verify(orderRepository, times(1)).findById(orderId);
        verify(orderRepository, times(1)).save(any(Order.class));
        verify(webSocketHandler, times(1)).broadcastOrderUpdate(anyLong(), anyString(), anyString());
    }

    @Test
    void testUpdateStatus_nonExistingOrder() {
        // 准备测试数据
        Long orderId = 1L;
        OrderStatusDto statusDto = new OrderStatusDto();
        statusDto.setStatus(OrderStatus.COMPLETED.name());

        // 模拟行为
        when(orderRepository.findById(orderId)).thenReturn(Optional.empty());

        // 执行测试
        Order result = orderService.updateStatus(orderId, statusDto);

        // 验证结果
        assertNull(result);
        verify(orderRepository, times(1)).findById(orderId);
        verify(orderRepository, never()).save(any(Order.class));
        verify(webSocketHandler, never()).broadcastOrderUpdate(anyLong(), anyString(), anyString());
    }

    @Test
    void testExportOrdersCsv() {
        // 准备测试数据
        List<Order> orders = new ArrayList<>();
        Order order1 = new Order("[{\"name\":\"商品1\",\"quantity\":1,\"price\":100.0}]", new BigDecimal("100.0"),
                OrderStatus.PENDING);
        order1.setId(1L);
        orders.add(order1);

        // 模拟行为
        when(orderRepository.findAll()).thenReturn(orders);

        // 执行测试
        String result = orderService.exportOrdersCsv(null, null);

        // 验证结果
        assertNotNull(result);
        verify(orderRepository, times(1)).findAll();
    }

    @Test
    void testExportOrdersExcel() {
        // 准备测试数据
        List<Order> orders = new ArrayList<>();
        Order order1 = new Order("[{\"name\":\"商品1\",\"quantity\":1,\"price\":100.0}]", new BigDecimal("100.0"),
                OrderStatus.PENDING);
        order1.setId(1L);
        orders.add(order1);

        // 模拟行为
        when(orderRepository.findAll()).thenReturn(orders);

        // 执行测试
        byte[] result = orderService.exportOrdersExcel(null, null, null, null, null);

        // 验证结果
        assertNotNull(result);
        verify(orderRepository, times(1)).findAll();
    }
}
