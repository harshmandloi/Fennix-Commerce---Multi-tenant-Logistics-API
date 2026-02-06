package com.example.FennixCommerceJavaAssignment.dto;

import com.example.FennixCommerceJavaAssignment.model.enums.FulfillmentOverallStatus;
import com.example.FennixCommerceJavaAssignment.model.enums.FinancialStatus;
import com.example.FennixCommerceJavaAssignment.model.enums.OrderStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
public class OrderCreateRequest {
    
    @NotNull(message = "orgId is required")
    private UUID orgId;
    
    @NotNull(message = "websiteId is required")
    private UUID websiteId;
    
    @NotNull(message = "externalOrderId is required")
    private String externalOrderId;
    
    private String externalOrderNumber;
    
    private OrderStatus status;
    
    private FinancialStatus financialStatus;
    
    private FulfillmentOverallStatus fulfillmentStatus;
    
    @Email(message = "Invalid email format")
    private String customerEmail;
    
    @PositiveOrZero(message = "orderTotal must be positive or zero")
    private BigDecimal orderTotal;
    
    private String currency;
    
    private LocalDateTime orderCreatedAt;
    
    private LocalDateTime orderUpdatedAt;
    
    private List<OrderItemCreateRequest> orderItems; 
}

