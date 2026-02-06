package com.example.FennixCommerceJavaAssignment.dto;

import com.example.FennixCommerceJavaAssignment.model.enums.TrackingEventSource;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class TrackingEventResponse {
    
    private UUID id;
    private UUID trackingId;
    private LocalDateTime eventTime;
    private String eventCode;
    private String eventDescription;
    private String eventCity;
    private String eventState;
    private String eventCountry;
    private String eventZip;
    private TrackingEventSource source;
    private String eventHash;
    private LocalDateTime createdAt;
}

