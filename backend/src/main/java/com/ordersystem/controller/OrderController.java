package com.ordersystem.controller;

import com.ordersystem.dto.OrderExportRequest;
import com.ordersystem.dto.OrderRequest;
import com.ordersystem.dto.OrderStatusDto;
import com.ordersystem.model.Order;
import com.ordersystem.model.OrderStatus;
import com.ordersystem.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/orders")
@Validated
@Tag(name = "订单管理", description = "订单查询和操作API")
public class OrderController {

    private static final Logger logger = LoggerFactory.getLogger(OrderController.class);
    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    @Operation(summary = "获取所有订单", description = "返回订单列表")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "成功获取订单列表")
    })
    public List<Order> listOrders() {
        logger.info("开始获取所有订单");
        List<Order> orders = orderService.listAll();
        // 过滤只返回备餐中和已完成的订单
        List<Order> filteredOrders = orders.stream()
                .filter(order -> order.getStatus() == OrderStatus.PREPARING
                        || order.getStatus() == OrderStatus.COMPLETED)
                .collect(Collectors.toList());
        logger.info("获取订单列表成功，共 {} 条记录，过滤后 {} 条", orders.size(), filteredOrders.size());
        return filteredOrders;
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取单个订单", description = "根据ID获取订单详情")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "成功获取订单"),
            @ApiResponse(responseCode = "404", description = "订单不存在")
    })
    public ResponseEntity<Order> getOrder(
            @Parameter(description = "订单ID") @PathVariable Long id) {
        logger.info("开始获取订单，ID: {}", id);
        Order order = orderService.findById(id);
        if (order != null) {
            logger.info("获取订单成功，ID: {}", id);
            return ResponseEntity.ok(order);
        } else {
            logger.warn("订单不存在，ID: {}", id);
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping
    @Operation(summary = "创建订单", description = "创建新订单")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "成功创建订单")
    })
    public ResponseEntity<Order> createOrder(@Valid @RequestBody OrderRequest request) {
        logger.info("开始创建订单，总价: {}", request.getTotalPrice());
        Order created = orderService.create(request);
        logger.info("创建订单成功，ID: {}", created.getId());
        return ResponseEntity.ok(created);
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "更新订单状态", description = "更新订单状态")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "成功更新订单状态"),
            @ApiResponse(responseCode = "404", description = "订单不存在")
    })
    public ResponseEntity<Order> updateOrderStatus(
            @Parameter(description = "订单ID") @PathVariable Long id,
            @Valid @RequestBody OrderStatusDto statusDto) {
        logger.info("开始更新订单状态，ID: {}, 新状态: {}", id, statusDto.getStatus());
        Order updated = orderService.updateStatus(id, statusDto);
        if (updated != null) {
            logger.info("更新订单状态成功，ID: {}, 状态: {}", id, updated.getStatus());
            return ResponseEntity.ok(updated);
        } else {
            logger.warn("订单不存在，ID: {}", id);
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/export")
    @Operation(summary = "导出订单CSV", description = "导出订单数据为CSV格式")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "成功导出CSV")
    })
    public ResponseEntity<String> exportOrders(
            @Parameter(description = "搜索订单ID") @RequestParam(required = false) String searchId,
            @Parameter(description = "订单状态过滤") @RequestParam(required = false) String status) {
        logger.info("开始导出订单CSV，搜索ID: {}, 状态: {}", searchId, status);
        String csv = orderService.exportOrdersCsv(searchId, status);
        logger.info("导出订单CSV成功");
        return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=orders_export.csv")
                .header("Content-Type", "text/csv; charset=UTF-8")
                .body("\uFEFF" + csv);
    }

    @GetMapping("/export/excel")
    @Operation(summary = "导出订单Excel", description = "导出订单数据为Excel格式")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "成功导出Excel")
    })
    public ResponseEntity<byte[]> exportOrdersExcel(
            @Parameter(description = "搜索订单ID") @RequestParam(required = false) String searchId,
            @Parameter(description = "订单状态过滤") @RequestParam(required = false) String status,
            @Parameter(description = "开始日期") @RequestParam(required = false) String startDate,
            @Parameter(description = "结束日期") @RequestParam(required = false) String endDate) {
        logger.info("开始导出订单Excel，搜索ID: {}, 状态: {}, 开始日期: {}, 结束日期: {}", searchId, status, startDate, endDate);
        byte[] excelData = orderService.exportOrdersExcel(searchId, status, startDate, endDate, null);
        logger.info("导出订单Excel成功，数据大小: {} 字节", excelData.length);
        return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=orders_export.xlsx")
                .header("Content-Type", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
                .body(excelData);
    }

    @PostMapping("/export/excel")
    @Operation(summary = "导出选中订单Excel", description = "导出选中的订单数据为Excel格式")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "成功导出Excel")
    })
    public ResponseEntity<byte[]> exportSelectedOrdersExcel(@Valid @RequestBody OrderExportRequest request) {
        logger.info("开始导出选中订单Excel，搜索ID: {}, 状态: {}, 开始日期: {}, 结束日期: {}, 选中ID数量: {}",
                request.getSearchId(), request.getStatus(), request.getStartDate(), request.getEndDate(),
                request.getSelectedIds() != null ? request.getSelectedIds().size() : 0);
        byte[] excelData = orderService.exportOrdersExcel(request.getSearchId(), request.getStatus(),
                request.getStartDate(), request.getEndDate(), request.getSelectedIds());
        logger.info("导出选中订单Excel成功，数据大小: {} 字节", excelData.length);
        return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=orders_export_selected.xlsx")
                .header("Content-Type", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
                .body(excelData);
    }

    @PostMapping("/{id}/pay")
    @Operation(summary = "处理订单支付", description = "处理订单支付")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "成功处理支付"),
            @ApiResponse(responseCode = "404", description = "订单不存在"),
            @ApiResponse(responseCode = "400", description = "支付失败")
    })
    public ResponseEntity<Order> processPayment(
            @Parameter(description = "订单ID") @PathVariable Long id,
            @RequestBody java.util.Map<String, String> request) {
        String paymentMethod = request.get("paymentMethod");
        String paymentId = request.get("paymentId");
        logger.info("开始处理订单支付，订单ID: {}, 支付方式: {}, 支付ID: {}", id, paymentMethod, paymentId);
        Order updated = orderService.processPayment(id, paymentMethod, paymentId);
        if (updated != null) {
            logger.info("处理订单支付成功，订单ID: {}", id);
            return ResponseEntity.ok(updated);
        } else {
            logger.warn("处理订单支付失败，订单ID: {}", id);
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/{id}/refund")
    @Operation(summary = "处理订单退款", description = "处理订单退款")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "成功处理退款"),
            @ApiResponse(responseCode = "404", description = "订单不存在"),
            @ApiResponse(responseCode = "400", description = "退款失败")
    })
    public ResponseEntity<Order> refundPayment(
            @Parameter(description = "订单ID") @PathVariable Long id,
            @RequestBody java.util.Map<String, String> request) {
        String refundReason = request.get("refundReason");
        logger.info("开始处理订单退款，订单ID: {}, 退款原因: {}", id, refundReason);
        Order updated = orderService.refundPayment(id, refundReason);
        if (updated != null) {
            logger.info("处理订单退款成功，订单ID: {}", id);
            return ResponseEntity.ok(updated);
        } else {
            logger.warn("处理订单退款失败，订单ID: {}", id);
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/payment-status/{status}")
    @Operation(summary = "根据支付状态查询订单", description = "根据支付状态查询订单")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "成功获取订单列表")
    })
    public java.util.List<Order> listOrdersByPaymentStatus(
            @Parameter(description = "支付状态") @PathVariable String status) {
        logger.info("开始根据支付状态查询订单，状态: {}", status);
        com.ordersystem.model.PaymentStatus paymentStatus = com.ordersystem.model.PaymentStatus.valueOf(status);
        java.util.List<Order> orders = orderService.listByPaymentStatus(paymentStatus);
        logger.info("根据支付状态查询订单成功，共 {} 条记录", orders.size());
        return orders;
    }
}
