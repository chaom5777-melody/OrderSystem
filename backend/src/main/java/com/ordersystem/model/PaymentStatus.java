package com.ordersystem.model;

public enum PaymentStatus {
    UNPAID,    // 未支付
    PAID,      // 已支付
    REFUNDED,  // 已退款
    FAILED     // 支付失败
}