package com.example.FennixCommerceJavaAssignment.dto;

import com.example.FennixCommerceJavaAssignment.model.enums.TrackingStatus;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class TrackingUpdateRequest {
    
    private String trackingNumber;
    
    private String trackingUrl;
    
    private String carrier;
    
    private TrackingStatus status;
    
    private Boolean isPrimary;
    
    private LocalDateTime lastEventAt;
}

