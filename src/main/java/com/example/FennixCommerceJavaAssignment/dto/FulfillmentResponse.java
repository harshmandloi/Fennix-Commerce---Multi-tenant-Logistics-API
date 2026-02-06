package com.example.FennixCommerceJavaAssignment.dto;

import com.example.FennixCommerceJavaAssignment.model.enums.FulfillmentStatus;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class FulfillmentResponse {
    
    private UUID id;
    private UUID orderId;
    private String externalFulfillmentId;
    private FulfillmentStatus status;
    private String carrier;
    private String serviceLevel;
    private LocalDateTime shippedAt;
    private LocalDateTime deliveredAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

