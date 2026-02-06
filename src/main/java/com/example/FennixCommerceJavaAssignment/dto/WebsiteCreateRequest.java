package com.example.FennixCommerceJavaAssignment.dto;

import com.example.FennixCommerceJavaAssignment.model.enums.Platform;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.UUID;

@Data
public class WebsiteCreateRequest {
    
    @NotNull(message = "orgId is required")
    private UUID orgId;
    
    @NotBlank(message = "Website code is required")
    private String code;
    
    @NotBlank(message = "Website name is required")
    private String name;
    
    private Platform platform = Platform.OTHER;
    
    private String domain;
}

