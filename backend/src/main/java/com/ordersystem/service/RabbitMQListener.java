package com.ordersystem.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import com.ordersystem.config.RabbitMQConfig;
import com.ordersystem.model.Order;
import com.ordersystem.model.OrderStatus;
import com.ordersystem.model.PaymentStatus;
import com.ordersystem.repository.OrderRepository;

@Service
@ConditionalOnProperty(name = "ordersystem.messaging.rabbitmq.enabled", havingValue = "true")
public class RabbitMQListener {

    private static final Logger logger = LoggerFactory.getLogger(RabbitMQListener.class);
    private final OrderRepository orderRepository;
    private final RabbitTemplate rabbitTemplate;

    public RabbitMQListener(OrderRepository orderRepository, RabbitTemplate rabbitTemplate) {
        this.orderRepository = orderRepository;
        this.rabbitTemplate = rabbitTemplate;
    }

    @RabbitListener(queues = RabbitMQConfig.ORDER_TIMEOUT_QUEUE)
    public void handleOrderTimeout(Long orderId) {
        try {
            logger.info("处理订单超时，订单ID: {}", orderId);
            orderRepository.findById(orderId).ifPresent(order -> {
                if (order.getStatus() == OrderStatus.PENDING && order.getPaymentStatus() == PaymentStatus.UNPAID) {
                    logger.info("取消超时未支付订单，订单ID: {}", orderId);
                    order.setStatus(OrderStatus.CANCELLED);
                    orderRepository.save(order);
                } else {
                    logger.info("订单已处理，无需取消，订单ID: {}", orderId);
                }
            });
        } catch (Exception e) {
            logger.error("处理订单超时消息失败，订单ID: {}", orderId, e);
            // 消息重试逻辑
            handleMessageRetry("order.timeout", orderId, e);
        }
    }

    @RabbitListener(queues = RabbitMQConfig.ORDER_STATUS_QUEUE)
    public void handleOrderStatusChange(RabbitMQSender.OrderStatusMessage statusMessage) {
        try {
            logger.info("处理订单状态变更消息，订单ID: {}, 状态: {}, 消息: {}",
                    statusMessage.getOrderId(), statusMessage.getStatus(), statusMessage.getMessage());
            // 这里可以添加订单状态变更的处理逻辑，例如发送通知、更新缓存等
            // 示例：记录订单状态变更日志
            logger.info("订单状态变更记录: 订单ID={}, 状态={}, 支付状态={}, 消息={}",
                    statusMessage.getOrderId(), statusMessage.getStatus(),
                    statusMessage.getPaymentStatus(), statusMessage.getMessage());
        } catch (Exception e) {
            logger.error("处理订单状态变更消息失败，订单ID: {}", statusMessage.getOrderId(), e);
            // 消息重试逻辑
            handleMessageRetry("order.status", statusMessage, e);
        }
    }

    @RabbitListener(queues = RabbitMQConfig.DEAD_LETTER_QUEUE)
    public void handleDeadLetter(Object message) {
        logger.error("处理死信队列消息，消息内容: {}", message);
        // 这里可以添加死信消息的处理逻辑，例如记录到数据库、发送告警等
    }

    private void handleMessageRetry(String routingKey, Object message, Exception e) {
        // 简单的重试逻辑：如果消息处理失败，可以重新发送到队列
        // 实际生产环境中，应该根据重试次数和失败原因进行更复杂的处理
        logger.warn("消息处理失败，准备重试，路由键: {}, 消息: {}", routingKey, message);
        try {
            // 重新发送消息到对应的交换机
            if ("order.timeout".equals(routingKey)) {
                rabbitTemplate.convertAndSend(
                        RabbitMQConfig.ORDER_EXCHANGE,
                        RabbitMQConfig.ORDER_TIMEOUT_ROUTING_KEY,
                        message);
            } else if ("order.status".equals(routingKey)) {
                rabbitTemplate.convertAndSend(
                        RabbitMQConfig.ORDER_STATUS_EXCHANGE,
                        RabbitMQConfig.ORDER_STATUS_ROUTING_KEY,
                        message);
            }
        } catch (Exception ex) {
            logger.error("消息重试发送失败", ex);
        }
    }
}
