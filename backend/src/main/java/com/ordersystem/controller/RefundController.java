package com.ordersystem.controller;

import com.ordersystem.model.RefundRequest;
import com.ordersystem.model.RefundRequest.RefundStatus;
import com.ordersystem.service.RefundService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/refunds")
public class RefundController {

    @Autowired
    private RefundService refundService;

    // 创建退款申请
    @PostMapping
    public ResponseEntity<RefundRequest> createRefundRequest(
            @RequestHeader("X-User-Id") Long userId,
            @RequestBody Map<String, Object> request) {
        Long orderId = Long.valueOf(request.get("orderId").toString());
        BigDecimal refundAmount = new BigDecimal(request.get("refundAmount").toString());
        String refundReason = (String) request.get("refundReason");
        
        RefundRequest refundRequest = refundService.createRefundRequest(orderId, refundAmount, refundReason, userId);
        return new ResponseEntity<>(refundRequest, HttpStatus.CREATED);
    }

    // 获取退款申请详情
    @GetMapping("/{refundRequestId}")
    public ResponseEntity<RefundRequest> getRefundRequestById(@PathVariable Long refundRequestId) {
        RefundRequest refundRequest = refundService.getRefundRequestById(refundRequestId);
        return new ResponseEntity<>(refundRequest, HttpStatus.OK);
    }

    // 获取订单的退款申请
    @GetMapping("/order/{orderId}")
    public ResponseEntity<List<RefundRequest>> getRefundRequestsByOrderId(@PathVariable Long orderId) {
        List<RefundRequest> refundRequests = refundService.getRefundRequestsByOrderId(orderId);
        return new ResponseEntity<>(refundRequests, HttpStatus.OK);
    }

    // 获取所有退款申请（管理员）
    @GetMapping
    public ResponseEntity<List<RefundRequest>> getAllRefundRequests(
            @RequestParam(required = false) String status) {
        List<RefundRequest> refundRequests;
        if (status != null) {
            refundRequests = refundService.getRefundRequestsByStatus(RefundStatus.valueOf(status));
        } else {
            refundRequests = refundService.getAllRefundRequests();
        }
        return new ResponseEntity<>(refundRequests, HttpStatus.OK);
    }

    // 处理退款申请（管理员）
    @PutMapping("/{refundRequestId}/process")
    public ResponseEntity<RefundRequest> processRefundRequest(
            @RequestHeader("X-User-Id") Long processorId,
            @PathVariable Long refundRequestId,
            @RequestBody Map<String, Object> request) {
        String status = (String) request.get("status");
        String processorNotes = (String) request.get("processorNotes");
        
        RefundRequest refundRequest = refundService.processRefundRequest(
                refundRequestId,
                RefundStatus.valueOf(status),
                processorNotes,
                processorId
        );
        return new ResponseEntity<>(refundRequest, HttpStatus.OK);
    }

    // 取消退款申请
    @PutMapping("/{refundRequestId}/cancel")
    public ResponseEntity<RefundRequest> cancelRefundRequest(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long refundRequestId) {
        RefundRequest refundRequest = refundService.cancelRefundRequest(refundRequestId, userId);
        return new ResponseEntity<>(refundRequest, HttpStatus.OK);
    }

    // 获取退款统计信息
    @GetMapping("/statistics")
    public ResponseEntity<RefundService.RefundStatistics> getRefundStatistics() {
        RefundService.RefundStatistics statistics = refundService.getRefundStatistics();
        return new ResponseEntity<>(statistics, HttpStatus.OK);
    }
}