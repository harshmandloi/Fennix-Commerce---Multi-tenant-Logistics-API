package com.example.FennixCommerceJavaAssignment.service;

import com.example.FennixCommerceJavaAssignment.dto.*;
import com.example.FennixCommerceJavaAssignment.exception.BadRequestException;
import com.example.FennixCommerceJavaAssignment.exception.ResourceNotFoundException;
import com.example.FennixCommerceJavaAssignment.model.entity.Organization;
import com.example.FennixCommerceJavaAssignment.model.enums.OrgStatus;
import com.example.FennixCommerceJavaAssignment.repository.OrganizationRepository;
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
public class OrganizationService {
    
    private final OrganizationRepository organizationRepository;
    
    public OrganizationService(OrganizationRepository organizationRepository) {
        this.organizationRepository = organizationRepository;
    }
    
    public OrganizationResponse createOrganization(OrganizationCreateRequest request) {
        if (organizationRepository.findByName(request.getName()).isPresent()) {
            throw new BadRequestException("Organization with name '" + request.getName() + "' already exists");
        }
        
        Organization organization = new Organization();
        organization.setName(request.getName());
        organization.setStatus(OrgStatus.ACTIVE);
        
        Organization saved = organizationRepository.save(organization);
        return toResponse(saved);
    }
    
    public OrganizationResponse getOrganizationById(UUID orgId) {
        Organization organization = organizationRepository.findById(orgId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization not found: " + orgId));
        return toResponse(organization);
    }
    
    public OrganizationResponse updateOrganization(UUID orgId, OrganizationUpdateRequest request) {
        Organization organization = organizationRepository.findById(orgId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization not found: " + orgId));
        
        if (request.getName() != null && !request.getName().equals(organization.getName())) {
            if (organizationRepository.findByName(request.getName()).isPresent()) {
                throw new BadRequestException("Organization with name '" + request.getName() + "' already exists");
            }
            organization.setName(request.getName());
        }
        
        if (request.getStatus() != null) {
            organization.setStatus(request.getStatus());
        }
        
        Organization saved = organizationRepository.save(organization);
        return toResponse(saved);
    }
    
    public void deleteOrganization(UUID orgId) {
        Organization organization = organizationRepository.findById(orgId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization not found: " + orgId));
        organizationRepository.delete(organization);
    }
    
    public PagedResponse<OrganizationResponse> listOrganizations(
            OrgStatus status,
            String name,
            LocalDateTime from,
            LocalDateTime to,
            int page, int size, String sort) {
        
        Pageable pageable = createPageable(page, size, sort);
        Page<Organization> orgPage = organizationRepository.searchOrganizations(status, name, from, to, pageable);
        
        List<OrganizationResponse> responses = orgPage.getContent().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
        
        return new PagedResponse<>(
                responses,
                orgPage.getNumber(),
                orgPage.getSize(),
                orgPage.getTotalElements()
        );
    }
    
    private OrganizationResponse toResponse(Organization organization) {
        OrganizationResponse response = new OrganizationResponse();
        response.setId(organization.getId());
        response.setName(organization.getName());
        response.setStatus(organization.getStatus());
        response.setCreatedAt(organization.getCreatedAt());
        response.setUpdatedAt(organization.getUpdatedAt());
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

