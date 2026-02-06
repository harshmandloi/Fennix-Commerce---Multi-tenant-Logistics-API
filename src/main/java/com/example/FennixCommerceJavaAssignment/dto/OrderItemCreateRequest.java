package com.example.FennixCommerceJavaAssignment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class OrderItemCreateRequest {
    
    @NotBlank(message = "lineItemId is required")
    private String lineItemId;
    
    private String sku;
    
    private String productTitle;
    
    @NotNull(message = "quantity is required")
    @Positive(message = "quantity must be positive")
    private Integer quantity;
    
    @NotNull(message = "unitPrice is required")
    @PositiveOrZero(message = "unitPrice must be positive or zero")
    private BigDecimal unitPrice;
    
    private BigDecimal totalPrice; 
}

