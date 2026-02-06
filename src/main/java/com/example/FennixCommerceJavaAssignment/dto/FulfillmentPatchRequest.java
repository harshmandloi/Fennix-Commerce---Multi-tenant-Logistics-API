package com.example.FennixCommerceJavaAssignment.dto;

import com.example.FennixCommerceJavaAssignment.model.enums.FulfillmentStatus;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class FulfillmentPatchRequest {
    
    private FulfillmentStatus status;
    private String carrier;
    private String serviceLevel;
    private LocalDateTime shippedAt;
    private LocalDateTime deliveredAt;
}

