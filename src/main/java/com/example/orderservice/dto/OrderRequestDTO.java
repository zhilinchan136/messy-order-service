package com.example.orderservice.dto;

import com.example.orderservice.entity.CustomerType;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class OrderRequestDTO {

    private CustomerType customerType;

    private List<OrderItemRequestDTO> items;
}
