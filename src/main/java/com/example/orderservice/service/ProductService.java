package com.example.orderservice.service;

import com.example.orderservice.dto.ProductDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class ProductService {

    @Value("${product.service.url}")
    private String productServiceUrl;

    @Autowired
    private RestTemplate restTemplate;

    public ProductDTO getProduct(Long productId) {
        ProductDTO productDTO = restTemplate.getForObject(
                productServiceUrl + "/api/products/" + productId,
                ProductDTO.class
        );
        return productDTO;
    }
}
