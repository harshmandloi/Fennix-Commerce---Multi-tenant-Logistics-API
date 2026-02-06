package com.example.FennixCommerceJavaAssignment.service;

import com.example.FennixCommerceJavaAssignment.dto.*;
import com.example.FennixCommerceJavaAssignment.exception.BadRequestException;
import com.example.FennixCommerceJavaAssignment.exception.ResourceNotFoundException;
import com.example.FennixCommerceJavaAssignment.model.entity.Organization;
import com.example.FennixCommerceJavaAssignment.model.entity.Website;
import com.example.FennixCommerceJavaAssignment.model.enums.Platform;
import com.example.FennixCommerceJavaAssignment.model.enums.WebsiteStatus;
import com.example.FennixCommerceJavaAssignment.repository.OrganizationRepository;
import com.example.FennixCommerceJavaAssignment.repository.WebsiteRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class WebsiteService {
    
    private final WebsiteRepository websiteRepository;
    private final OrganizationRepository organizationRepository;
    
    public WebsiteService(WebsiteRepository websiteRepository,
                         OrganizationRepository organizationRepository) {
        this.websiteRepository = websiteRepository;
        this.organizationRepository = organizationRepository;
    }
    
    public WebsiteResponse createWebsite(WebsiteCreateRequest request) {
        Organization organization = organizationRepository.findById(request.getOrgId())
                .orElseThrow(() -> new ResourceNotFoundException("Organization not found: " + request.getOrgId()));
        
        if (websiteRepository.findByOrganizationIdAndCode(request.getOrgId(), request.getCode()).isPresent()) {
            throw new BadRequestException("Website with code '" + request.getCode() + "' already exists for this organization");
        }
        
        Website website = new Website();
        website.setOrganization(organization);
        website.setCode(request.getCode());
        website.setName(request.getName());
        website.setPlatform(request.getPlatform());
        website.setDomain(request.getDomain());
        website.setStatus(WebsiteStatus.ACTIVE);
        
        Website saved = websiteRepository.save(website);
        return toResponse(saved);
    }
    
    public WebsiteResponse getWebsiteById(UUID websiteId) {
        Website website = websiteRepository.findById(websiteId)
                .orElseThrow(() -> new ResourceNotFoundException("Website not found: " + websiteId));
        return toResponse(website);
    }
    
    public WebsiteResponse updateWebsite(UUID websiteId, WebsiteUpdateRequest request) {
        Website website = websiteRepository.findById(websiteId)
                .orElseThrow(() -> new ResourceNotFoundException("Website not found: " + websiteId));
        
        if (request.getOrgId() != null) {
            Organization organization = organizationRepository.findById(request.getOrgId())
                    .orElseThrow(() -> new ResourceNotFoundException("Organization not found: " + request.getOrgId()));
            website.setOrganization(organization);
        }
        
        if (request.getCode() != null && !request.getCode().equals(website.getCode())) {
            if (websiteRepository.findByOrganizationIdAndCode(website.getOrgId(), request.getCode()).isPresent()) {
                throw new BadRequestException("Website with code '" + request.getCode() + "' already exists for this organization");
            }
            website.setCode(request.getCode());
        }
        
        if (request.getName() != null) {
            website.setName(request.getName());
        }
        
        if (request.getPlatform() != null) {
            website.setPlatform(request.getPlatform());
        }
        
        if (request.getDomain() != null) {
            website.setDomain(request.getDomain());
        }
        
        if (request.getStatus() != null) {
            website.setStatus(request.getStatus());
        }
        
        Website saved = websiteRepository.save(website);
        return toResponse(saved);
    }
    
    public void deleteWebsite(UUID websiteId) {
        Website website = websiteRepository.findById(websiteId)
                .orElseThrow(() -> new ResourceNotFoundException("Website not found: " + websiteId));
        websiteRepository.delete(website);
    }
    
    public PagedResponse<WebsiteResponse> listWebsites(
            UUID orgId,
            WebsiteStatus status,
            Platform platform,
            String code,
            String domain,
            LocalDateTime from,
            LocalDateTime to,
            int page, int size, String sort) {
        
        Pageable pageable = createPageable(page, size, sort);
        Page<Website> websitePage = websiteRepository.searchWebsites(
                orgId, status, platform, code, domain, from, to, pageable
        );
        
        List<WebsiteResponse> responses = websitePage.getContent().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
        
        return new PagedResponse<>(
                responses,
                websitePage.getNumber(),
                websitePage.getSize(),
                websitePage.getTotalElements()
        );
    }
    
    private WebsiteResponse toResponse(Website website) {
        WebsiteResponse response = new WebsiteResponse();
        response.setId(website.getId());
        response.setOrgId(website.getOrgId());
        response.setCode(website.getCode());
        response.setName(website.getName());
        response.setPlatform(website.getPlatform());
        response.setDomain(website.getDomain());
        response.setStatus(website.getStatus());
        response.setCreatedAt(website.getCreatedAt());
        response.setUpdatedAt(website.getUpdatedAt());
        return response;
    }
    
    private Pageable createPageable(int page, int size, String sort) {
        Sort sortObj = Sort.by(Sort.Direction.DESC, "updatedAt");
        if (sort != null && !sort.isEmpty() && sort.contains(",")) {
            String[] parts = sort.split(",");
            if (parts.length == 2) {
                Sort.Direction direction = "asc".equalsIgnoreCase(parts[1]) 
                    ? Sort.Direction.ASC 
                    : Sort.Direction.DESC;
                sortObj = Sort.by(direction, parts[0]);
            }
        }
        return PageRequest.of(page, size, sortObj);
    }
}

