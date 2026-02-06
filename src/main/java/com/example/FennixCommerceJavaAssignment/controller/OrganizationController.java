package com.example.FennixCommerceJavaAssignment.controller;

import com.example.FennixCommerceJavaAssignment.dto.*;
import com.example.FennixCommerceJavaAssignment.model.enums.OrgStatus;
import com.example.FennixCommerceJavaAssignment.service.OrganizationService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.UUID;

@RestController
@RequestMapping("/organizations")
public class OrganizationController {
    
    private final OrganizationService organizationService;
    
    public OrganizationController(OrganizationService organizationService) {
        this.organizationService = organizationService;
    }
    
    @PostMapping
    public ResponseEntity<OrganizationResponse> createOrganization(@Valid @RequestBody OrganizationCreateRequest request) {
        OrganizationResponse response = organizationService.createOrganization(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @GetMapping("/{orgId}")
    public ResponseEntity<OrganizationResponse> getOrganizationById(@PathVariable UUID orgId) {
        OrganizationResponse response = organizationService.getOrganizationById(orgId);
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/{orgId}")
    public ResponseEntity<OrganizationResponse> updateOrganization(
            @PathVariable UUID orgId,
            @Valid @RequestBody OrganizationUpdateRequest request) {
        OrganizationResponse response = organizationService.updateOrganization(orgId, request);
        return ResponseEntity.ok(response);
    }
    
    @DeleteMapping("/{orgId}")
    public ResponseEntity<Void> deleteOrganization(@PathVariable UUID orgId) {
        organizationService.deleteOrganization(orgId);
        return ResponseEntity.noContent().build();
    }
    
    @GetMapping
    public ResponseEntity<PagedResponse<OrganizationResponse>> listOrganizations(
            @RequestParam(required = false) OrgStatus status,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size,
            @RequestParam(defaultValue = "updatedAt,desc") String sort) {
        
        PagedResponse<OrganizationResponse> response = organizationService.listOrganizations(
                status, name, from, to, page, size, sort
        );
        return ResponseEntity.ok(response);
    }
}

