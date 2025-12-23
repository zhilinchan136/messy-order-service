package com.example.orderservice.controller;

import com.example.orderservice.dto.*;
import com.example.orderservice.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
public class OrderController {
    
    @Autowired
    private OrderService orderService;

    @PostMapping("/order")
    public ResponseEntity<OrderResponseDTO> makeOrder(@RequestBody OrderRequestDTO orderRequestDTO) {
        OrderResponseDTO orderResponseDTO = orderService.createOrder(orderRequestDTO);
        if (!ObjectUtils.isEmpty(orderResponseDTO)) {
            return ResponseEntity.status(HttpStatus.CREATED).body(orderResponseDTO);
        } else {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    // BAD: Another giant method with duplicated logic
    @GetMapping("/order/{id}")
    public ResponseEntity<OrderDetailsResponseDTO> getOrder(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.getOrder(id));
    }
    
    // BAD: Another method with performance issues
    @GetMapping("/analytics/popular")
    public ResponseEntity<List<PopularProductDTO>> getPopularProducts() {
        return ResponseEntity.ok(orderService.getPopularProducts());

    }
    
    // BAD: No validation, no proper response
    @PutMapping("/order/{id}/status")
    public ResponseEntity<String> updateStatus(@PathVariable Long id, @RequestBody UpdateOrderStatusRequestDTO updateOrderStatusRequestDTO) {

        orderService.updateOrderStatus(id, updateOrderStatusRequestDTO);
        return ResponseEntity.ok("Status updated");
    }
}
