package com.example.FennixCommerceJavaAssignment.dto;

import com.example.FennixCommerceJavaAssignment.model.enums.TrackingEventSource;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class TrackingEventCreateRequest {
    
    @NotNull(message = "Event time is required")
    private LocalDateTime eventTime;
    
    @NotBlank(message = "Event code is required")
    private String eventCode;
    
    private String eventDescription;
    
    private String eventCity;
    
    private String eventState;
    
    private String eventCountry;
    
    private String eventZip;
    
    private TrackingEventSource source = TrackingEventSource.OTHER;
    
    private String eventHash; 
}

