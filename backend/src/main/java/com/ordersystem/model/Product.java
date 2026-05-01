package com.ordersystem.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "product", indexes = {
        @Index(name = "idx_product_name", columnList = "name"),
        @Index(name = "idx_product_is_new", columnList = "isNew"),
        @Index(name = "idx_product_category", columnList = "category_id")
})
@JsonIgnoreProperties({ "hibernateLazyInitializer", "handler", "new" })
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(length = 1000)
    private String description;

    @Column(nullable = false)
    private BigDecimal price;

    private String imageUrl;

    @Column(name = "is_new")
    private Boolean isNew = false;

    @Column(name = "category_id")
    private Long categoryId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", insertable = false, updatable = false)
    @JsonIgnore
    private Category category;

    @Column(name = "stock")
    private Integer stock = 0;

    @Column(name = "average_rating")
    private Double averageRating = 0.0;

    @Column(name = "comment_count")
    private Integer commentCount = 0;

    @Column(name = "order_count")
    private Integer orderCount = 0;

    private OffsetDateTime createdAt;

    public Product() {
    }

    public Product(String name, String description, BigDecimal price, String imageUrl, Boolean isNew, Category category,
            Integer stock) {
        this.name = name;
        this.description = description;
        this.price = price;
        this.imageUrl = imageUrl;
        this.isNew = isNew != null ? isNew : false;
        this.category = category;
        this.stock = stock != null ? stock : 0;
        this.averageRating = 0.0;
        this.commentCount = 0;
        this.createdAt = OffsetDateTime.now();
    }

    public Product(String name, String description, BigDecimal price, String imageUrl, Category category,
            Integer stock) {
        this(name, description, price, imageUrl, false, category, stock);
    }

    public Product(String name, String description, BigDecimal price, String imageUrl) {
        this(name, description, price, imageUrl, false, null, 0);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public Boolean isNew() {
        return getIsNew();
    }

    public Boolean getIsNew() {
        return isNew != null ? isNew : false;
    }

    public void setIsNew(Boolean isNew) {
        this.isNew = isNew != null ? isNew : false;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public Integer getStock() {
        return stock != null ? stock : 0;
    }

    public void setStock(Integer stock) {
        this.stock = stock != null ? stock : 0;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(OffsetDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public Double getAverageRating() {
        return averageRating != null ? averageRating : 0.0;
    }

    public void setAverageRating(Double averageRating) {
        this.averageRating = averageRating != null ? averageRating : 0.0;
    }

    public Integer getCommentCount() {
        return commentCount != null ? commentCount : 0;
    }

    public void setCommentCount(Integer commentCount) {
        this.commentCount = commentCount != null ? commentCount : 0;
    }

    public Integer getOrderCount() {
        return orderCount != null ? orderCount : 0;
    }

    public void setOrderCount(Integer orderCount) {
        this.orderCount = orderCount != null ? orderCount : 0;
    }
}