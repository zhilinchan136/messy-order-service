package com.example.orderservice.dto;

import com.example.orderservice.entity.OrderStatus;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OrderDetailsResponseDTO {

    private Long orderId;
    private OrderStatus status;
    private String message;
    private double total;

    public OrderDetailsResponseDTO(Long orderId, OrderStatus status, String message, double total) {
        this.orderId = orderId;
        this.status = status;
        this.message = message;
        this.total = total;
    }
}

