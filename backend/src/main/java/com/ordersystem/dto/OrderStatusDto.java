package com.ordersystem.dto;

import jakarta.validation.constraints.NotNull;

public class OrderStatusDto {

    @NotNull
    private String status;

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
