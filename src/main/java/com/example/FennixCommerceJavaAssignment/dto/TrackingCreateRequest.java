package com.example.FennixCommerceJavaAssignment.dto;

import com.example.FennixCommerceJavaAssignment.model.enums.TrackingStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

@Data
public class TrackingCreateRequest {
    
    @NotBlank(message = "Tracking number is required")
    private String trackingNumber;
    
    private String trackingUrl;
    
    private String carrier;
    
    private TrackingStatus status = TrackingStatus.UNKNOWN;
    
    private Boolean isPrimary = false;
    
    @Valid
    private List<TrackingEventCreateRequest> trackingEvents; 
}

