package com.example.orderservice.dto;

import com.example.orderservice.entity.OrderStatus;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateOrderStatusRequestDTO {

    private OrderStatus status;
}

