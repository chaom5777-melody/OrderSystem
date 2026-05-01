package com.ordersystem.service;

import com.ordersystem.model.Order;
import com.ordersystem.model.PaymentStatus;
import com.ordersystem.model.RefundRequest;
import com.ordersystem.model.RefundRequest.RefundStatus;
import com.ordersystem.repository.OrderRepository;
import com.ordersystem.repository.RefundRequestRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class RefundService {

    private static final Logger logger = LoggerFactory.getLogger(RefundService.class);

    @Autowired
    private RefundRequestRepository refundRequestRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private PaymentService paymentService;

    // 创建退款申请
    @Transactional
    public RefundRequest createRefundRequest(Long orderId, BigDecimal refundAmount, String refundReason, Long userId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));

        // 检查订单状态
        if (order.getPaymentStatus() != PaymentStatus.PAID) {
            throw new IllegalArgumentException("Order is not in paid status");
        }

        // 检查退款金额
        if (refundAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Refund amount must be greater than zero");
        }

        if (refundAmount.compareTo(order.getTotalPrice()) > 0) {
            throw new IllegalArgumentException("Refund amount cannot exceed order total price");
        }

        // 检查是否已有未处理的退款申请
        List<RefundRequest> existingRequests = refundRequestRepository.findByOrderIdAndStatusIn(
                orderId, List.of(RefundStatus.PENDING, RefundStatus.PROCESSING, RefundStatus.APPROVED));
        if (!existingRequests.isEmpty()) {
            throw new IllegalArgumentException("There is already a pending refund request for this order");
        }

        // 创建退款申请
        RefundRequest refundRequest = new RefundRequest(order, refundAmount, refundReason);
        RefundRequest savedRequest = refundRequestRepository.save(refundRequest);

        logger.info("Created refund request {} for order {} with amount {}", savedRequest.getId(), orderId, refundAmount);
        return savedRequest;
    }

    // 处理退款申请（管理员操作）
    @Transactional
    public RefundRequest processRefundRequest(Long refundRequestId, RefundStatus status, String processorNotes, Long processorId) {
        RefundRequest refundRequest = refundRequestRepository.findById(refundRequestId)
                .orElseThrow(() -> new IllegalArgumentException("Refund request not found"));

        if (refundRequest.getStatus() != RefundStatus.PENDING) {
            throw new IllegalArgumentException("Refund request is not in pending status");
        }

        refundRequest.setStatus(status);
        refundRequest.setProcessorId(processorId);
        refundRequest.setProcessorNotes(processorNotes);
        refundRequest.setProcessedAt(LocalDateTime.now());

        if (status == RefundStatus.APPROVED) {
            // 生成退款订单号
            String refundId = generateRefundId();
            refundRequest.setRefundId(refundId);
            refundRequest.setStatus(RefundStatus.PROCESSING);

            // 调用支付服务处理退款
            try {
                Order updatedOrder = paymentService.processRefund(
                        refundRequest.getOrder().getId(),
                        refundRequest.getRefundReason(),
                        refundRequest.getRefundAmount().doubleValue()
                );
                refundRequest.setStatus(RefundStatus.COMPLETED);
                logger.info("Refund request {} approved and processed successfully", refundRequestId);
            } catch (Exception e) {
                refundRequest.setStatus(RefundStatus.FAILED);
                logger.error("Failed to process refund for request {}", refundRequestId, e);
            }
        } else if (status == RefundStatus.REJECTED) {
            logger.info("Refund request {} rejected", refundRequestId);
        }

        return refundRequestRepository.save(refundRequest);
    }

    // 获取退款申请详情
    public RefundRequest getRefundRequestById(Long refundRequestId) {
        return refundRequestRepository.findById(refundRequestId)
                .orElseThrow(() -> new IllegalArgumentException("Refund request not found"));
    }

    // 获取订单的退款申请
    public List<RefundRequest> getRefundRequestsByOrderId(Long orderId) {
        return refundRequestRepository.findByOrderId(orderId);
    }

    // 获取所有退款申请
    public List<RefundRequest> getAllRefundRequests() {
        return refundRequestRepository.findAll();
    }

    // 获取指定状态的退款申请
    public List<RefundRequest> getRefundRequestsByStatus(RefundStatus status) {
        return refundRequestRepository.findByStatus(status);
    }

    // 取消退款申请
    @Transactional
    public RefundRequest cancelRefundRequest(Long refundRequestId, Long userId) {
        RefundRequest refundRequest = refundRequestRepository.findById(refundRequestId)
                .orElseThrow(() -> new IllegalArgumentException("Refund request not found"));

        if (refundRequest.getStatus() != RefundStatus.PENDING) {
            throw new IllegalArgumentException("Only pending refund requests can be cancelled");
        }

        refundRequest.setStatus(RefundStatus.REJECTED);
        refundRequest.setProcessorId(userId);
        refundRequest.setProcessorNotes("Cancelled by user");
        refundRequest.setProcessedAt(LocalDateTime.now());

        RefundRequest updatedRequest = refundRequestRepository.save(refundRequest);
        logger.info("Cancelled refund request {}", refundRequestId);
        return updatedRequest;
    }

    // 生成退款订单号
    private String generateRefundId() {
        return "REF" + UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase();
    }

    // 获取退款统计信息
    public RefundStatistics getRefundStatistics() {
        long pendingCount = refundRequestRepository.countByStatus(RefundStatus.PENDING);
        long approvedCount = refundRequestRepository.countByStatus(RefundStatus.APPROVED);
        long rejectedCount = refundRequestRepository.countByStatus(RefundStatus.REJECTED);
        long completedCount = refundRequestRepository.countByStatus(RefundStatus.COMPLETED);
        long failedCount = refundRequestRepository.countByStatus(RefundStatus.FAILED);

        return new RefundStatistics(pendingCount, approvedCount, rejectedCount, completedCount, failedCount);
    }

    // 退款统计信息类
    public static class RefundStatistics {
        private final long pendingCount;
        private final long approvedCount;
        private final long rejectedCount;
        private final long completedCount;
        private final long failedCount;

        public RefundStatistics(long pendingCount, long approvedCount, long rejectedCount, long completedCount, long failedCount) {
            this.pendingCount = pendingCount;
            this.approvedCount = approvedCount;
            this.rejectedCount = rejectedCount;
            this.completedCount = completedCount;
            this.failedCount = failedCount;
        }

        public long getPendingCount() {
            return pendingCount;
        }

        public long getApprovedCount() {
            return approvedCount;
        }

        public long getRejectedCount() {
            return rejectedCount;
        }

        public long getCompletedCount() {
            return completedCount;
        }

        public long getFailedCount() {
            return failedCount;
        }

        public long getTotalCount() {
            return pendingCount + approvedCount + rejectedCount + completedCount + failedCount;
        }
    }
}