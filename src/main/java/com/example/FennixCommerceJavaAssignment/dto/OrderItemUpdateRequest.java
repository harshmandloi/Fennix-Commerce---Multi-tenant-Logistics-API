package com.example.FennixCommerceJavaAssignment.dto;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class OrderItemUpdateRequest {
    
    private String lineItemId;
    
    private String sku;
    
    private String productTitle;
    
    @Positive(message = "quantity must be positive")
    private Integer quantity;
    
    @PositiveOrZero(message = "unitPrice must be positive or zero")
    private BigDecimal unitPrice;
    
    private BigDecimal totalPrice;
}

