package com.ordersystem.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import com.ordersystem.config.RabbitMQConfig;
import com.ordersystem.model.Order;

@Service
@ConditionalOnProperty(name = "ordersystem.messaging.rabbitmq.enabled", havingValue = "true")
public class RabbitMQSender {

    private static final Logger logger = LoggerFactory.getLogger(RabbitMQSender.class);
    private final RabbitTemplate rabbitTemplate;

    public RabbitMQSender(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void sendOrderTimeoutMessage(Long orderId) {
        logger.info("发送订单超时消息，订单ID: {}", orderId);
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.ORDER_DELAY_EXCHANGE,
                RabbitMQConfig.ORDER_DELAY_ROUTING_KEY,
                orderId);
    }
    
    public void sendOrderStatusMessage(Order order, String message) {
        logger.info("发送订单状态变更消息，订单ID: {}, 状态: {}, 消息: {}", 
                order.getId(), order.getStatus(), message);
        OrderStatusMessage statusMessage = new OrderStatusMessage(
                order.getId(),
                order.getStatus().name(),
                order.getPaymentStatus().name(),
                message
        );
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.ORDER_STATUS_EXCHANGE,
                RabbitMQConfig.ORDER_STATUS_ROUTING_KEY,
                statusMessage);
    }
    
    // 内部类，用于封装订单状态消息
    public static class OrderStatusMessage {
        private Long orderId;
        private String status;
        private String paymentStatus;
        private String message;
        
        public OrderStatusMessage(Long orderId, String status, String paymentStatus, String message) {
            this.orderId = orderId;
            this.status = status;
            this.paymentStatus = paymentStatus;
            this.message = message;
        }
        
        public Long getOrderId() {
            return orderId;
        }
        
        public void setOrderId(Long orderId) {
            this.orderId = orderId;
        }
        
        public String getStatus() {
            return status;
        }
        
        public void setStatus(String status) {
            this.status = status;
        }
        
        public String getPaymentStatus() {
            return paymentStatus;
        }
        
        public void setPaymentStatus(String paymentStatus) {
            this.paymentStatus = paymentStatus;
        }
        
        public String getMessage() {
            return message;
        }
        
        public void setMessage(String message) {
            this.message = message;
        }
    }
}
