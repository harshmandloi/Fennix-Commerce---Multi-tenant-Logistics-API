package com.example.FennixCommerceJavaAssignment.dto;

import com.example.FennixCommerceJavaAssignment.model.enums.TrackingStatus;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class TrackingResponse {
    
    private UUID id;
    private UUID orderId;
    private UUID fulfillmentId;
    private String trackingNumber;
    private String trackingUrl;
    private String carrier;
    private TrackingStatus status;
    private Boolean isPrimary;
    private LocalDateTime lastEventAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

