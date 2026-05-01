package com.ordersystem.model;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

@Entity
@Table(name = "orders", indexes = {
        @Index(name = "idx_order_status", columnList = "status"),
        @Index(name = "idx_order_created_at", columnList = "createdAt"),
        @Index(name = "idx_order_status_created", columnList = "status, createdAt"),
        @Index(name = "idx_order_total_price", columnList = "totalPrice"),
        @Index(name = "idx_order_payment_status", columnList = "paymentStatus")
})
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Lob
    @Column(nullable = false, columnDefinition = "LONGTEXT")
    private String itemsJson;

    @Column(nullable = false)
    private BigDecimal totalPrice;

    @Enumerated(EnumType.STRING)
    private OrderStatus status;

    @Enumerated(EnumType.STRING)
    private PaymentStatus paymentStatus;

    private String paymentMethod;

    private String paymentId;

    private OffsetDateTime paymentTime;

    private OffsetDateTime createdAt;

    @Transient
    private List<Map<String, Object>> items;

    private static final ObjectMapper objectMapper = new ObjectMapper();

    public Order() {
    }

    public Order(String itemsJson, BigDecimal totalPrice, OrderStatus status) {
        this.itemsJson = itemsJson;
        this.totalPrice = totalPrice;
        this.status = status;
        this.paymentStatus = PaymentStatus.UNPAID;
        this.createdAt = OffsetDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getItemsJson() {
        return itemsJson;
    }

    public void setItemsJson(String itemsJson) {
        this.itemsJson = itemsJson;
        this.items = parseItems(itemsJson);
    }

    public List<Map<String, Object>> getItems() {
        if (this.items == null) {
            this.items = parseItems(this.itemsJson);
        }
        return this.items;
    }

    public void setItems(List<Map<String, Object>> items) {
        this.items = items;
        if (items != null) {
            try {
                this.itemsJson = objectMapper.writeValueAsString(items);
            } catch (Exception e) {
                this.itemsJson = "[]";
            }
        }
    }

    private List<Map<String, Object>> parseItems(String json) {
        if (json == null || json.isBlank()) {
            return List.of();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<List<Map<String, Object>>>() {
            });
        } catch (Exception e) {
            return List.of();
        }
    }

    public BigDecimal getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(BigDecimal totalPrice) {
        this.totalPrice = totalPrice;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(OffsetDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public PaymentStatus getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(PaymentStatus paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(String paymentId) {
        this.paymentId = paymentId;
    }

    public OffsetDateTime getPaymentTime() {
        return paymentTime;
    }

    public void setPaymentTime(OffsetDateTime paymentTime) {
        this.paymentTime = paymentTime;
    }
}
