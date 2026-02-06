package com.example.FennixCommerceJavaAssignment.dto;

import com.example.FennixCommerceJavaAssignment.model.enums.OrgStatus;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class OrganizationUpdateRequest {
    
    @NotBlank(message = "Organization name is required")
    private String name;
    
    private OrgStatus status;
}

