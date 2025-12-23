package com.example.orderservice.dto;

import com.example.orderservice.entity.OrderStatus;

public class OrderResponseDTO {
    private Long orderId;
    private double total;
    private OrderStatus status;

    public OrderResponseDTO(Long orderId, double total, OrderStatus status) {
        this.orderId = orderId;
        this.total = total;
        this.status = status;
    }
}
