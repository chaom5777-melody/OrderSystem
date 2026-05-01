package com.ordersystem.service;

import com.ordersystem.dto.OrderItemDto;
import com.ordersystem.dto.OrderRequest;
import com.ordersystem.dto.OrderStatusDto;
import com.ordersystem.model.Order;
import com.ordersystem.model.OrderStatus;
import com.ordersystem.model.PaymentStatus;
import com.ordersystem.model.Product;
import com.ordersystem.repository.OrderRepository;
import com.ordersystem.util.DateTimeUtil;
import com.ordersystem.util.JsonUtil;
import com.ordersystem.websocket.OrderWebSocketHandler;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class OrderService {

    private static final Logger logger = LoggerFactory.getLogger(OrderService.class);
    private final OrderRepository repository;
    private final OrderWebSocketHandler webSocketHandler;
    private final ProductService productService;
    private RabbitMQSender rabbitMQSender;

    public OrderService(OrderRepository repository, OrderWebSocketHandler webSocketHandler,
            ProductService productService) {
        this.repository = repository;
        this.webSocketHandler = webSocketHandler;
        this.productService = productService;
    }

    @Autowired(required = false)
    public void setRabbitMQSender(RabbitMQSender rabbitMQSender) {
        this.rabbitMQSender = rabbitMQSender;
    }

    public List<Order> listAll() {
        logger.info("查询所有订单");
        return repository.findAllByOrderByIdAsc();
    }

    @CacheEvict(value = "orders", allEntries = true)
    public Order create(OrderRequest request) {
        logger.info("创建订单，总价: {}", request.getTotalPrice());
        try {
            List<OrderItemDto> itemsWithImage = request.getItems().stream().map(item -> {
                if (item.getProductId() != null) {
                    Product product = productService.findById(item.getProductId());
                    if (product != null && product.getImageUrl() != null) {
                        item.setImageUrl(product.getImageUrl());
                    }
                }
                return item;
            }).collect(Collectors.toList());

            String itemsJson = JsonUtil.toJson(itemsWithImage);
            Order order = new Order(itemsJson, request.getTotalPrice(), OrderStatus.PENDING);
            Order savedOrder = repository.save(order);

            String message = "新订单已创建，等待支付";
            webSocketHandler.broadcastOrderUpdate(savedOrder.getId(), savedOrder.getStatus().name(), message);

            if (rabbitMQSender != null) {
                rabbitMQSender.sendOrderTimeoutMessage(savedOrder.getId());
                rabbitMQSender.sendOrderStatusMessage(savedOrder, message);
            }

            return savedOrder;
        } catch (Exception e) {
            logger.error("序列化订单项失败", e);
            throw new IllegalStateException("无法序列化订单项", e);
        }
    }

    @Cacheable(value = "orders", key = "#id")
    public Order findById(Long id) {
        logger.info("根据ID查询订单: {}", id);
        return repository.findById(id).orElse(null);
    }

    @CacheEvict(value = "orders", allEntries = true)
    public Order updateStatus(Long id, OrderStatusDto statusDto) {
        logger.info("更新订单状态: {} - {}", id, statusDto.getStatus());
        return repository.findById(id).map(order -> {
            OrderStatus oldStatus = order.getStatus();
            order.setStatus(OrderStatus.valueOf(statusDto.getStatus()));
            Order updatedOrder = repository.save(order);

            String message = String.format("订单状态从 %s 变更为 %s", oldStatus.name(), updatedOrder.getStatus().name());
            webSocketHandler.broadcastOrderUpdate(updatedOrder.getId(), updatedOrder.getStatus().name(), message);

            if (rabbitMQSender != null) {
                rabbitMQSender.sendOrderStatusMessage(updatedOrder, message);
            }

            return updatedOrder;
        }).orElse(null);
    }

    @CacheEvict(value = "orders", allEntries = true)
    public Order processPayment(Long id, String paymentMethod, String paymentId) {
        logger.info("处理订单支付，订单ID: {}, 支付方式: {}, 支付ID: {}", id, paymentMethod, paymentId);
        return repository.findById(id).map(order -> {
            if (order.getPaymentStatus() != PaymentStatus.UNPAID) {
                logger.warn("订单已经支付，订单ID: {}", id);
                return null;
            }

            order.setPaymentStatus(PaymentStatus.PAID);
            order.setPaymentMethod(paymentMethod);
            order.setPaymentId(paymentId);
            order.setPaymentTime(OffsetDateTime.now());
            order.setStatus(OrderStatus.PREPARING);

            Order updatedOrder = repository.save(order);

            String message = String.format("订单已支付，支付方式: %s", paymentMethod);
            webSocketHandler.broadcastOrderUpdate(updatedOrder.getId(), updatedOrder.getStatus().name(), message);

            if (rabbitMQSender != null) {
                rabbitMQSender.sendOrderStatusMessage(updatedOrder, message);
            }

            List<Map<String, Object>> items = updatedOrder.getItems();
            if (items != null) {
                for (Map<String, Object> item : items) {
                    try {
                        Object productIdObj = item.get("productId");
                        if (productIdObj == null) {
                            productIdObj = item.get("id");
                        }
                        if (productIdObj != null) {
                            Long productId = Long.valueOf(productIdObj.toString());
                            Integer quantity = Integer.valueOf(item.get("quantity").toString());
                            productService.incrementOrderCount(productId, quantity);
                        }
                    } catch (Exception e) {
                        logger.error("更新商品下单次数失败: {}", item, e);
                    }
                }
            }

            return updatedOrder;
        }).orElse(null);
    }

    @CacheEvict(value = "orders", allEntries = true)
    public Order refundPayment(Long id, String refundReason) {
        logger.info("处理订单退款，订单ID: {}, 退款原因: {}", id, refundReason);
        return repository.findById(id).map(order -> {
            if (order.getPaymentStatus() != PaymentStatus.PAID) {
                logger.warn("订单未支付，无法退款，订单ID: {}", id);
                return null;
            }

            order.setPaymentStatus(PaymentStatus.REFUNDED);
            order.setStatus(OrderStatus.CANCELLED);

            Order updatedOrder = repository.save(order);

            String message = String.format("订单已退款，退款原因: %s", refundReason);
            webSocketHandler.broadcastOrderUpdate(updatedOrder.getId(), updatedOrder.getStatus().name(), message);

            if (rabbitMQSender != null) {
                rabbitMQSender.sendOrderStatusMessage(updatedOrder, message);
            }

            return updatedOrder;
        }).orElse(null);
    }

    public List<Order> listByPaymentStatus(PaymentStatus paymentStatus) {
        logger.info("根据支付状态查询订单: {}", paymentStatus);
        return repository.findAll().stream()
                .filter(order -> order.getPaymentStatus() == paymentStatus)
                .collect(Collectors.toList());
    }

    public String exportOrdersCsv(String searchId, String statusFilter) {
        logger.info("导出订单CSV，搜索ID: {}, 状态: {}", searchId, statusFilter);
        List<Order> filtered = filterOrders(searchId, statusFilter, null, null, null);

        if (searchId != null && !searchId.isBlank()) {
            filtered = filtered.stream()
                    .filter(order -> String.valueOf(order.getId()).contains(searchId.trim()))
                    .collect(Collectors.toList());
        }

        StringBuilder builder = new StringBuilder();
        builder.append("订单编号,总价,状态,创建时间,商品明细\n");
        for (Order order : filtered) {
            String itemsJson = order.getItemsJson().replaceAll("\\r?\\n", " ").replaceAll(",", "，");
            builder.append(order.getId())
                    .append(',')
                    .append(order.getTotalPrice())
                    .append(',')
                    .append(order.getStatus())
                    .append(',')
                    .append(order.getCreatedAt())
                    .append(',')
                    .append('"').append(itemsJson).append('"')
                    .append('\n');
        }
        return builder.toString();
    }

    public byte[] exportOrdersExcel(String searchId, String statusFilter, String startDate, String endDate,
            List<Long> selectedIds) {
        logger.info("导出订单Excel，搜索ID: {}, 状态: {}, 开始日期: {}, 结束日期: {}", searchId, statusFilter, startDate, endDate);
        List<Order> filtered = filterOrders(searchId, statusFilter, startDate, endDate, selectedIds);

        try (XSSFWorkbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            XSSFSheet sheet = workbook.createSheet("订单导出");
            String[] headers = { "订单编号", "总价", "状态", "创建时间", "商品明细" };
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                headerRow.createCell(i).setCellValue(headers[i]);
            }

            int rowIndex = 1;
            for (Order order : filtered) {
                Row row = sheet.createRow(rowIndex++);
                row.createCell(0).setCellValue(order.getId());
                row.createCell(1).setCellValue(order.getTotalPrice().toString());
                row.createCell(2).setCellValue(order.getStatus().name());
                row.createCell(3).setCellValue(DateTimeUtil.formatDateTime(order.getCreatedAt()));
                row.createCell(4).setCellValue(JsonUtil.formatItemsJson(order.getItemsJson()));
            }

            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(out);
            return out.toByteArray();
        } catch (IOException e) {
            logger.error("生成Excel失败", e);
            throw new IllegalStateException("生成Excel失败", e);
        }
    }

    private List<Order> filterOrders(String searchId, String statusFilter, String startDate, String endDate,
            List<Long> selectedIds) {
        if (selectedIds != null && !selectedIds.isEmpty()) {
            return repository.findAllById(selectedIds);
        }

        LocalDateTime start = DateTimeUtil.parseDateTime(startDate);
        LocalDateTime end = DateTimeUtil.parseDateTime(endDate);

        if (statusFilter != null && !statusFilter.isBlank() && start != null && end != null) {
            return repository.findByStatusAndCreatedAtBetween(OrderStatus.valueOf(statusFilter.trim()), start, end);
        } else if (statusFilter != null && !statusFilter.isBlank()) {
            return repository.findByStatus(OrderStatus.valueOf(statusFilter.trim()));
        } else if (start != null && end != null) {
            return repository.findByCreatedAtBetween(start, end);
        } else {
            return repository.findAllByOrderByIdAsc();
        }
    }
}
