package com.example.FennixCommerceJavaAssignment.controller;

import com.example.FennixCommerceJavaAssignment.dto.*;
import com.example.FennixCommerceJavaAssignment.model.enums.Platform;
import com.example.FennixCommerceJavaAssignment.model.enums.WebsiteStatus;
import com.example.FennixCommerceJavaAssignment.service.WebsiteService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.UUID;

@RestController
@RequestMapping("/websites")
public class WebsiteController {
    
    private final WebsiteService websiteService;
    
    public WebsiteController(WebsiteService websiteService) {
        this.websiteService = websiteService;
    }
    
    @PostMapping
    public ResponseEntity<WebsiteResponse> createWebsite(@Valid @RequestBody WebsiteCreateRequest request) {
        WebsiteResponse response = websiteService.createWebsite(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @GetMapping("/{websiteId}")
    public ResponseEntity<WebsiteResponse> getWebsiteById(@PathVariable UUID websiteId) {
        WebsiteResponse response = websiteService.getWebsiteById(websiteId);
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/{websiteId}")
    public ResponseEntity<WebsiteResponse> updateWebsite(
            @PathVariable UUID websiteId,
            @Valid @RequestBody WebsiteUpdateRequest request) {
        WebsiteResponse response = websiteService.updateWebsite(websiteId, request);
        return ResponseEntity.ok(response);
    }
    
    @DeleteMapping("/{websiteId}")
    public ResponseEntity<Void> deleteWebsite(@PathVariable UUID websiteId) {
        websiteService.deleteWebsite(websiteId);
        return ResponseEntity.noContent().build();
    }
    
    @GetMapping
    public ResponseEntity<PagedResponse<WebsiteResponse>> listWebsites(
            @RequestParam UUID orgId,
            @RequestParam(required = false) WebsiteStatus status,
            @RequestParam(required = false) Platform platform,
            @RequestParam(required = false) String code,
            @RequestParam(required = false) String domain,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size,
            @RequestParam(defaultValue = "updatedAt,desc") String sort) {
        
        PagedResponse<WebsiteResponse> response = websiteService.listWebsites(
                orgId, status, platform, code, domain, from, to, page, size, sort
        );
        return ResponseEntity.ok(response);
    }
}

