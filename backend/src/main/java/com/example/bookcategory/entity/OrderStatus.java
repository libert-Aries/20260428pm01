package com.example.bookcategory.entity;

public enum OrderStatus {
    PENDING("待审批"),
    APPROVED("已审批"),
    WAITING("待到货"),
    RECEIVED("已到货"),
    CANCELLED("已取消");

    private final String description;

    OrderStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}