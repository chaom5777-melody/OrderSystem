package com.ordersystem.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public class OrderItemDto {

    private static final BigDecimal MAX_PRICE = new BigDecimal("99999.99");

    private Long productId;

    private Long id;

    @NotBlank(message = "商品名称不能为空")
    @Size(min = 1, max = 100, message = "商品名称长度必须在1-100之间")
    private String name;

    @NotNull(message = "商品数量不能为空")
    @Min(value = 1, message = "商品数量必须大于0")
    @Max(value = 999, message = "商品数量不能超过999")
    private Integer quantity;

    @NotNull(message = "商品价格不能为空")
    @Min(value = 1, message = "商品价格必须大于0")
    private BigDecimal price;

    @Size(max = 255, message = "图片URL长度不能超过255")
    private String imageUrl;

    @AssertTrue(message = "商品价格不能超过99999.99")
    public boolean isPriceValid() {
        if (price == null)
            return true;
        return price.compareTo(MAX_PRICE) <= 0;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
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

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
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
}
