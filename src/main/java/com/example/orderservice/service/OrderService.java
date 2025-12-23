package com.example.orderservice.service;

import com.example.orderservice.dto.*;
import com.example.orderservice.entity.CustomerType;
import com.example.orderservice.entity.Order;
import com.example.orderservice.entity.OrderItem;
import com.example.orderservice.entity.OrderStatus;
import com.example.orderservice.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductService productService;

    @Value("${shipping.free.threshold}")
    private double freeShippingThreshold;

    @Value("${shipping.cost}")
    private double shippingCost;

    public OrderResponseDTO createOrder(OrderRequestDTO orderRequestDTO) {
        double subtotal = calculateSubtotal(orderRequestDTO);
        double discountedTotal = calculateDiscountTotal(subtotal, orderRequestDTO.getCustomerType());
        double finalTotal = calculateShipping(discountedTotal);

        Order order = new Order();
        order.setCustomerType(orderRequestDTO.getCustomerType());
        order.setStatus(OrderStatus.PENDING);
        order.setTotal(finalTotal);

        orderRequestDTO.getItems().forEach(item ->
            order.getItems().add(new OrderItem(item.getProductId(), item.getQuantity()))
        );

        orderRepository.save(order);

        return new OrderResponseDTO(order.getId(), order.getTotal(), order.getStatus());
    }

    private double calculateSubtotal(OrderRequestDTO orderRequestDTO) {
        return orderRequestDTO.getItems().stream()
                .mapToDouble(item -> {
                    ProductDTO productDTO = productService.getProduct(item.getProductId());
                    if (item.getQuantity() > productDTO.getStock()) {
                        throw new IllegalStateException("Error: Not enough stock for product " + item.getProductId());
                    }
                    return productDTO.getPrice()
                            .multiply(BigDecimal.valueOf(item.getQuantity()))
                            .doubleValue();
                }).sum();
    }

    private double calculateDiscountTotal(double subtotal, CustomerType customerType) {
        return subtotal * (1 - customerType.getDiscount());
    }

    private double calculateShipping(double subtotal) {
        return subtotal >= freeShippingThreshold ? subtotal : subtotal + shippingCost;
    }

    public OrderDetailsResponseDTO getOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("No order found"));

        return new OrderDetailsResponseDTO(order.getId(), order.getStatus(), order.getStatus().getMessage(), order.getTotal());
    }

    public List<PopularProductDTO> getPopularProducts() {

        Map<Long, Long> productCountMap = new HashMap<>();

        orderRepository.findAll().forEach(order ->
                order.getItems().forEach(item ->
                        productCountMap.merge(item.getProductId(), 1L, Long::sum)
                )
        );

        return productCountMap.entrySet().stream()
                .map(e -> new PopularProductDTO(e.getKey(), e.getValue()))
                .sorted(Comparator.comparingLong(PopularProductDTO::getCount).reversed())
                .toList();
    }

    public void updateOrderStatus(Long orderId, UpdateOrderStatusRequestDTO request) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));

        order.setStatus(request.getStatus());
        orderRepository.save(order);
    }
}
