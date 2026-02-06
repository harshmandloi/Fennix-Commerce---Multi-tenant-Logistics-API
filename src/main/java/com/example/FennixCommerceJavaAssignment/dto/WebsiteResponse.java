package com.example.FennixCommerceJavaAssignment.dto;

import com.example.FennixCommerceJavaAssignment.model.enums.Platform;
import com.example.FennixCommerceJavaAssignment.model.enums.WebsiteStatus;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class WebsiteResponse {
    
    private UUID id;
    private UUID orgId;
    private String code;
    private String name;
    private Platform platform;
    private String domain;
    private WebsiteStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

