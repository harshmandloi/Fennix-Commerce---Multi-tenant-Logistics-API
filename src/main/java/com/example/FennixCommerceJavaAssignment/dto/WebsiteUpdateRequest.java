package com.example.FennixCommerceJavaAssignment.dto;

import com.example.FennixCommerceJavaAssignment.model.enums.Platform;
import com.example.FennixCommerceJavaAssignment.model.enums.WebsiteStatus;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.UUID;

@Data
public class WebsiteUpdateRequest {
    
    private UUID orgId;
    
    @NotBlank(message = "Website code is required")
    private String code;
    
    @NotBlank(message = "Website name is required")
    private String name;
    
    private Platform platform;
    
    private String domain;
    
    private WebsiteStatus status;
}

