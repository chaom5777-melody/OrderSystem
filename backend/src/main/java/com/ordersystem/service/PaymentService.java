package com.ordersystem.service;

import com.ordersystem.model.Order;
import com.ordersystem.model.PaymentStatus;
import com.ordersystem.repository.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;

@Service
public class PaymentService {

    private static final Logger logger = LoggerFactory.getLogger(PaymentService.class);

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderService orderService;

    // 支持的支付方式
    public enum PaymentMethod {
        ALIPAY, WECHAT_PAY, CREDIT_CARD, BANK_TRANSFER
    }

    // 发起支付
    @Transactional
    public Map<String, Object> initiatePayment(Long orderId, String paymentMethod) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));

        if (order.getPaymentStatus() != PaymentStatus.UNPAID) {
            throw new IllegalArgumentException("Order is not in unpaid status");
        }

        // 生成支付订单号
        String paymentId = generatePaymentId();

        // 根据支付方式生成支付链接或参数
        Map<String, Object> paymentInfo = generatePaymentInfo(order, paymentMethod, paymentId);

        // 更新订单的支付信息
        order.setPaymentMethod(paymentMethod);
        order.setPaymentId(paymentId);
        orderRepository.save(order);

        logger.info("Initiated payment for order {} with method {} and paymentId {}", orderId, paymentMethod,
                paymentId);
        return paymentInfo;
    }

    // 处理支付回调
    @Transactional
    public Order handlePaymentCallback(String paymentId, PaymentStatus paymentStatus,
            Map<String, Object> callbackData) {
        Order order = orderRepository.findAll().stream()
                .filter(o -> paymentId.equals(o.getPaymentId()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Order not found for paymentId: " + paymentId));

        if (order.getPaymentStatus() == PaymentStatus.PAID) {
            logger.warn("Payment already processed for order {}", order.getId());
            return order;
        }

        if (paymentStatus == PaymentStatus.PAID) {
            // 支付成功
            order.setPaymentStatus(PaymentStatus.PAID);
            order.setPaymentTime(OffsetDateTime.now());
            order.setStatus(com.ordersystem.model.OrderStatus.PREPARING);
        } else if (paymentStatus == PaymentStatus.FAILED) {
            // 支付失败
            order.setPaymentStatus(PaymentStatus.FAILED);
        }

        Order updatedOrder = orderRepository.save(order);
        logger.info("Handled payment callback for order {} with status {}", order.getId(), paymentStatus);
        return updatedOrder;
    }

    // 处理退款
    @Transactional
    public Order processRefund(Long orderId, String refundReason, double refundAmount) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));

        if (order.getPaymentStatus() != PaymentStatus.PAID) {
            throw new IllegalArgumentException("Order is not in paid status");
        }

        // 生成退款订单号
        String refundId = generateRefundId();

        // 这里可以调用支付平台的退款API
        boolean refundSuccess = callRefundAPI(order.getPaymentMethod(), order.getPaymentId(), refundId, refundAmount);

        if (refundSuccess) {
            order.setPaymentStatus(PaymentStatus.REFUNDED);
            order.setStatus(com.ordersystem.model.OrderStatus.CANCELLED);
            Order updatedOrder = orderRepository.save(order);
            logger.info("Processed refund for order {} with amount {}", orderId, refundAmount);
            return updatedOrder;
        } else {
            throw new RuntimeException("Refund failed");
        }
    }

    // 生成支付订单号
    private String generatePaymentId() {
        return "PAY" + UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase();
    }

    // 生成退款订单号
    private String generateRefundId() {
        return "REF" + UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase();
    }

    // 生成支付信息
    private Map<String, Object> generatePaymentInfo(Order order, String paymentMethod, String paymentId) {
        // 根据不同的支付方式生成不同的支付信息
        switch (PaymentMethod.valueOf(paymentMethod.toUpperCase())) {
            case ALIPAY:
                return generateAlipayInfo(order, paymentId);
            case WECHAT_PAY:
                return generateWechatPayInfo(order, paymentId);
            case CREDIT_CARD:
                return generateCreditCardInfo(order, paymentId);
            case BANK_TRANSFER:
                return generateBankTransferInfo(order, paymentId);
            default:
                throw new IllegalArgumentException("Unsupported payment method: " + paymentMethod);
        }
    }

    // 生成支付宝支付信息
    private Map<String, Object> generateAlipayInfo(Order order, String paymentId) {
        // 这里是模拟，实际应该调用支付宝API生成支付链接
        return Map.of(
                "paymentId", paymentId,
                "paymentMethod", "ALIPAY",
                "paymentUrl", "https://example.com/alipay/pay?orderId=" + order.getId() + "&paymentId=" + paymentId,
                "qrCode", "alipay://pay?orderId=" + order.getId() + "&amount=" + order.getTotalPrice());
    }

    // 生成微信支付信息
    private Map<String, Object> generateWechatPayInfo(Order order, String paymentId) {
        // 这里是模拟，实际应该调用微信支付API生成支付链接
        return Map.of(
                "paymentId", paymentId,
                "paymentMethod", "WECHAT_PAY",
                "paymentUrl", "https://example.com/wechat/pay?orderId=" + order.getId() + "&paymentId=" + paymentId,
                "qrCode", "weixin://pay?orderId=" + order.getId() + "&amount=" + order.getTotalPrice());
    }

    // 生成信用卡支付信息
    private Map<String, Object> generateCreditCardInfo(Order order, String paymentId) {
        // 这里是模拟，实际应该调用信用卡支付API生成支付表单
        return Map.of(
                "paymentId", paymentId,
                "paymentMethod", "CREDIT_CARD",
                "paymentFormUrl",
                "https://example.com/creditcard/pay?orderId=" + order.getId() + "&paymentId=" + paymentId);
    }

    // 生成银行转账支付信息
    private Map<String, Object> generateBankTransferInfo(Order order, String paymentId) {
        // 这里是模拟，实际应该生成银行转账信息
        return Map.of(
                "paymentId", paymentId,
                "paymentMethod", "BANK_TRANSFER",
                "bankName", "中国工商银行",
                "accountNumber", "6222021234567890123",
                "accountName", "订单系统",
                "amount", order.getTotalPrice(),
                "remark", "订单" + order.getId() + "支付");
    }

    // 调用退款API
    private boolean callRefundAPI(String paymentMethod, String paymentId, String refundId, double refundAmount) {
        // 这里是模拟，实际应该调用支付平台的退款API
        logger.info("Calling refund API for payment {} with amount {}", paymentId, refundAmount);
        // 模拟退款成功
        return true;
    }

    // 获取支付状态
    public PaymentStatus getPaymentStatus(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));
        return order.getPaymentStatus();
    }

    // 验证支付签名
    public boolean verifyPaymentSignature(Map<String, String> parameters, String signature) {
        // 这里是模拟，实际应该根据支付平台的签名验证规则进行验证
        logger.info("Verifying payment signature");
        // 模拟验证成功
        return true;
    }
}