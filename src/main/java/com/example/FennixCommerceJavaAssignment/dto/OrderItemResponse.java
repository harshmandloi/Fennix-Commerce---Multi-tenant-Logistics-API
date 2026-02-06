package com.example.FennixCommerceJavaAssignment.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class OrderItemResponse {
    
    private UUID id;
    private UUID orgId;
    private UUID orderId;
    private String lineItemId;
    private String sku;
    private String productTitle;
    private Integer quantity;
    private BigDecimal unitPrice;
    private BigDecimal totalPrice;
    private LocalDateTime createdAt;
}

