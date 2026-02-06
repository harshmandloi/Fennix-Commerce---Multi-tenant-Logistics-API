package com.example.FennixCommerceJavaAssignment.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
public class OrderIngestionRequest {
    
    @NotBlank(message = "externalOrderId is required")
    private String externalOrderId;
    
    private String externalOrderNumber;
    
    @NotNull(message = "storeId is required")
    private UUID storeId; 
    
    private String status;
    
    private String financialStatus;
    
    private String fulfillmentStatus;
    
    private String customerEmail;
    
    private BigDecimal orderTotal;
    
    private String currency;
    
    private LocalDateTime orderCreatedAt;
    
    private LocalDateTime orderUpdatedAt;
    
    @Valid
    private List<LineItemRequest> lineItems; 
    
    @Data
    public static class LineItemRequest {
        @NotBlank(message = "lineItemId is required")
        private String lineItemId;
        
        private String sku;
        
        private String productTitle;
        
        @NotNull(message = "quantity is required")
        private Integer quantity;
        
        @NotNull(message = "unitPrice is required")
        private BigDecimal unitPrice;
        
        private BigDecimal totalPrice; 
    }
}

