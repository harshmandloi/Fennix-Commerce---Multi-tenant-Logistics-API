package com.example.FennixCommerceJavaAssignment.service;

import com.example.FennixCommerceJavaAssignment.dto.*;
import com.example.FennixCommerceJavaAssignment.exception.BadRequestException;
import com.example.FennixCommerceJavaAssignment.exception.ResourceNotFoundException;
import com.example.FennixCommerceJavaAssignment.model.entity.Fulfillment;
import com.example.FennixCommerceJavaAssignment.model.entity.Tracking;
import com.example.FennixCommerceJavaAssignment.model.enums.TrackingStatus;
import com.example.FennixCommerceJavaAssignment.repository.FulfillmentRepository;
import com.example.FennixCommerceJavaAssignment.repository.TrackingRepository;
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
public class TrackingService {
    
    private final TrackingRepository trackingRepository;
    private final FulfillmentRepository fulfillmentRepository;
    private final TrackingEventService trackingEventService;
    
    public TrackingService(TrackingRepository trackingRepository,
                          FulfillmentRepository fulfillmentRepository,
                          TrackingEventService trackingEventService) {
        this.trackingRepository = trackingRepository;
        this.fulfillmentRepository = fulfillmentRepository;
        this.trackingEventService = trackingEventService;
    }
    
    public TrackingResponse createTracking(UUID tenantId, UUID orderId, UUID fulfillmentId, TrackingCreateRequest request) {
        Fulfillment fulfillment = fulfillmentRepository.findById(fulfillmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Fulfillment not found: " + fulfillmentId));
        
        if (!fulfillment.getOrgId().equals(tenantId)) {
            throw new BadRequestException("Fulfillment tenant mismatch");
        }
        if (!fulfillment.getOrderId().equals(orderId)) {
            throw new BadRequestException("Fulfillment does not belong to the specified order");
        }
        
        if (trackingRepository.findByOrganizationIdAndTrackingNumber(
                fulfillment.getOrgId(), request.getTrackingNumber()).isPresent()) {
            throw new BadRequestException("Tracking number already exists for this organization");
        }
        
        Tracking tracking = new Tracking();
        tracking.setFulfillment(fulfillment);
        tracking.setOrder(fulfillment.getOrder());
        tracking.setOrganization(fulfillment.getOrganization());
        tracking.setTrackingNumber(request.getTrackingNumber());
        tracking.setTrackingUrl(request.getTrackingUrl());
        tracking.setCarrier(request.getCarrier() != null ? request.getCarrier() : fulfillment.getCarrier());
        tracking.setStatus(request.getStatus() != null ? request.getStatus() : TrackingStatus.UNKNOWN);
        tracking.setIsPrimary(request.getIsPrimary() != null ? request.getIsPrimary() : false);
        
        Tracking saved = trackingRepository.save(tracking);

        if (request.getTrackingEvents() != null && !request.getTrackingEvents().isEmpty()) {
            for (TrackingEventCreateRequest eventRequest : request.getTrackingEvents()) {
                
                if (eventRequest.getEventHash() == null || eventRequest.getEventHash().isEmpty()) {
                    String hashInput = eventRequest.getEventCode() + 
                                      (eventRequest.getEventTime() != null ? eventRequest.getEventTime().toString() : "") +
                                      request.getTrackingNumber() + 
                                      System.currentTimeMillis();
                    eventRequest.setEventHash(generateEventHash(hashInput));
                }
                trackingEventService.createTrackingEvent(orderId, fulfillmentId, saved.getId(), eventRequest);
            }
        }
        
        return toResponse(saved);
    }
    
    public TrackingResponse createTracking(UUID orderId, UUID fulfillmentId, TrackingCreateRequest request) {
        Fulfillment fulfillment = fulfillmentRepository.findById(fulfillmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Fulfillment not found: " + fulfillmentId));
        
        if (!fulfillment.getOrderId().equals(orderId)) {
            throw new BadRequestException("Fulfillment does not belong to the specified order");
        }
        
        if (trackingRepository.findByOrganizationIdAndTrackingNumber(
                fulfillment.getOrgId(), request.getTrackingNumber()).isPresent()) {
            throw new BadRequestException("Tracking number already exists for this organization");
        }
        
        Tracking tracking = new Tracking();
        tracking.setFulfillment(fulfillment);
        tracking.setOrder(fulfillment.getOrder());
        tracking.setOrganization(fulfillment.getOrganization());
        tracking.setTrackingNumber(request.getTrackingNumber());
        tracking.setTrackingUrl(request.getTrackingUrl());
        tracking.setCarrier(request.getCarrier() != null ? request.getCarrier() : fulfillment.getCarrier());
        tracking.setStatus(request.getStatus() != null ? request.getStatus() : TrackingStatus.UNKNOWN);
        tracking.setIsPrimary(request.getIsPrimary() != null ? request.getIsPrimary() : false);
        
        Tracking saved = trackingRepository.save(tracking);

        if (request.getTrackingEvents() != null && !request.getTrackingEvents().isEmpty()) {
            for (TrackingEventCreateRequest eventRequest : request.getTrackingEvents()) {
                
                if (eventRequest.getEventHash() == null || eventRequest.getEventHash().isEmpty()) {
                    String hashInput = eventRequest.getEventCode() + 
                                      (eventRequest.getEventTime() != null ? eventRequest.getEventTime().toString() : "") +
                                      request.getTrackingNumber() + 
                                      System.currentTimeMillis();
                    eventRequest.setEventHash(generateEventHash(hashInput));
                }
                trackingEventService.createTrackingEvent(orderId, fulfillmentId, saved.getId(), eventRequest);
            }
        }
        
        return toResponse(saved);
    }
    
    private String generateEventHash(String input) {
        try {
            java.security.MessageDigest digest = java.security.MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (java.security.NoSuchAlgorithmException e) {
            
            return String.valueOf(input.hashCode());
        }
    }
    
    public TrackingResponse getTrackingById(UUID tenantId, UUID orderId, UUID fulfillmentId, UUID trackingId) {
        Tracking tracking = trackingRepository.findById(trackingId)
                .orElseThrow(() -> new ResourceNotFoundException("Tracking not found: " + trackingId));
        
        if (!tracking.getOrgId().equals(tenantId)) {
            throw new BadRequestException("Tracking tenant mismatch");
        }
        if (!tracking.getFulfillmentId().equals(fulfillmentId)) {
            throw new BadRequestException("Tracking does not belong to the specified fulfillment");
        }
        if (!tracking.getOrderId().equals(orderId)) {
            throw new BadRequestException("Tracking does not belong to the specified order");
        }
        
        return toResponse(tracking);
    }
    
    public TrackingResponse getTrackingById(UUID orderId, UUID fulfillmentId, UUID trackingId) {
        Tracking tracking = trackingRepository.findById(trackingId)
                .orElseThrow(() -> new ResourceNotFoundException("Tracking not found: " + trackingId));
        
        if (!tracking.getFulfillmentId().equals(fulfillmentId)) {
            throw new BadRequestException("Tracking does not belong to the specified fulfillment");
        }
        
        if (!tracking.getOrderId().equals(orderId)) {
            throw new BadRequestException("Tracking does not belong to the specified order");
        }
        
        return toResponse(tracking);
    }
    
    public TrackingResponse updateTracking(UUID tenantId, UUID orderId, UUID fulfillmentId, UUID trackingId, 
                                          TrackingUpdateRequest request) {
        Tracking tracking = trackingRepository.findById(trackingId)
                .orElseThrow(() -> new ResourceNotFoundException("Tracking not found: " + trackingId));
        
        if (!tracking.getOrgId().equals(tenantId)) {
            throw new BadRequestException("Tracking tenant mismatch");
        }
        if (!tracking.getFulfillmentId().equals(fulfillmentId)) {
            throw new BadRequestException("Tracking does not belong to the specified fulfillment");
        }
        if (!tracking.getOrderId().equals(orderId)) {
            throw new BadRequestException("Tracking does not belong to the specified order");
        }
        
        if (request.getTrackingNumber() != null) {
            tracking.setTrackingNumber(request.getTrackingNumber());
        }
        if (request.getTrackingUrl() != null) {
            tracking.setTrackingUrl(request.getTrackingUrl());
        }
        if (request.getCarrier() != null) {
            tracking.setCarrier(request.getCarrier());
        }
        if (request.getStatus() != null) {
            tracking.setStatus(request.getStatus());
        }
        if (request.getIsPrimary() != null) {
            tracking.setIsPrimary(request.getIsPrimary());
        }
        if (request.getLastEventAt() != null) {
            tracking.setLastEventAt(request.getLastEventAt());
        }
        
        Tracking saved = trackingRepository.save(tracking);
        return toResponse(saved);
    }
    
    public TrackingResponse updateTracking(UUID orderId, UUID fulfillmentId, UUID trackingId, 
                                          TrackingUpdateRequest request) {
        Tracking tracking = trackingRepository.findById(trackingId)
                .orElseThrow(() -> new ResourceNotFoundException("Tracking not found: " + trackingId));
        
        if (!tracking.getFulfillmentId().equals(fulfillmentId)) {
            throw new BadRequestException("Tracking does not belong to the specified fulfillment");
        }
        
        if (!tracking.getOrderId().equals(orderId)) {
            throw new BadRequestException("Tracking does not belong to the specified order");
        }
        
        if (request.getTrackingNumber() != null) {
            tracking.setTrackingNumber(request.getTrackingNumber());
        }
        if (request.getTrackingUrl() != null) {
            tracking.setTrackingUrl(request.getTrackingUrl());
        }
        if (request.getCarrier() != null) {
            tracking.setCarrier(request.getCarrier());
        }
        if (request.getStatus() != null) {
            tracking.setStatus(request.getStatus());
        }
        if (request.getIsPrimary() != null) {
            tracking.setIsPrimary(request.getIsPrimary());
        }
        if (request.getLastEventAt() != null) {
            tracking.setLastEventAt(request.getLastEventAt());
        }
        
        Tracking saved = trackingRepository.save(tracking);
        return toResponse(saved);
    }
    
    public TrackingResponse patchTracking(UUID tenantId, UUID orderId, UUID fulfillmentId, UUID trackingId, 
                                        TrackingPatchRequest request) {
        Tracking tracking = trackingRepository.findById(trackingId)
                .orElseThrow(() -> new ResourceNotFoundException("Tracking not found: " + trackingId));
        
        if (!tracking.getOrgId().equals(tenantId)) {
            throw new BadRequestException("Tracking tenant mismatch");
        }
        if (!tracking.getFulfillmentId().equals(fulfillmentId)) {
            throw new BadRequestException("Tracking does not belong to the specified fulfillment");
        }
        if (!tracking.getOrderId().equals(orderId)) {
            throw new BadRequestException("Tracking does not belong to the specified order");
        }
        
        if (request.getTrackingUrl() != null) {
            tracking.setTrackingUrl(request.getTrackingUrl());
        }
        if (request.getCarrier() != null) {
            tracking.setCarrier(request.getCarrier());
        }
        if (request.getStatus() != null) {
            tracking.setStatus(request.getStatus());
        }
        if (request.getIsPrimary() != null) {
            tracking.setIsPrimary(request.getIsPrimary());
        }
        if (request.getLastEventAt() != null) {
            tracking.setLastEventAt(request.getLastEventAt());
        }
        
        Tracking saved = trackingRepository.save(tracking);
        return toResponse(saved);
    }
    
    public TrackingResponse patchTracking(UUID orderId, UUID fulfillmentId, UUID trackingId, 
                                        TrackingPatchRequest request) {
        Tracking tracking = trackingRepository.findById(trackingId)
                .orElseThrow(() -> new ResourceNotFoundException("Tracking not found: " + trackingId));
        
        if (!tracking.getFulfillmentId().equals(fulfillmentId)) {
            throw new BadRequestException("Tracking does not belong to the specified fulfillment");
        }
        
        if (!tracking.getOrderId().equals(orderId)) {
            throw new BadRequestException("Tracking does not belong to the specified order");
        }
        
        if (request.getTrackingUrl() != null) {
            tracking.setTrackingUrl(request.getTrackingUrl());
        }
        if (request.getCarrier() != null) {
            tracking.setCarrier(request.getCarrier());
        }
        if (request.getStatus() != null) {
            tracking.setStatus(request.getStatus());
        }
        if (request.getIsPrimary() != null) {
            tracking.setIsPrimary(request.getIsPrimary());
        }
        if (request.getLastEventAt() != null) {
            tracking.setLastEventAt(request.getLastEventAt());
        }
        
        Tracking saved = trackingRepository.save(tracking);
        return toResponse(saved);
    }
    
    public void deleteTracking(UUID tenantId, UUID orderId, UUID fulfillmentId, UUID trackingId) {
        Tracking tracking = trackingRepository.findById(trackingId)
                .orElseThrow(() -> new ResourceNotFoundException("Tracking not found: " + trackingId));
        
        if (!tracking.getOrgId().equals(tenantId)) {
            throw new BadRequestException("Tracking tenant mismatch");
        }
        if (!tracking.getFulfillmentId().equals(fulfillmentId)) {
            throw new BadRequestException("Tracking does not belong to the specified fulfillment");
        }
        if (!tracking.getOrderId().equals(orderId)) {
            throw new BadRequestException("Tracking does not belong to the specified order");
        }
        
        trackingRepository.deleteById(trackingId);
    }
    
    public void deleteTracking(UUID orderId, UUID fulfillmentId, UUID trackingId) {
        Tracking tracking = trackingRepository.findById(trackingId)
                .orElseThrow(() -> new ResourceNotFoundException("Tracking not found: " + trackingId));
        
        if (!tracking.getFulfillmentId().equals(fulfillmentId)) {
            throw new BadRequestException("Tracking does not belong to the specified fulfillment");
        }
        
        if (!tracking.getOrderId().equals(orderId)) {
            throw new BadRequestException("Tracking does not belong to the specified order");
        }
        
        trackingRepository.deleteById(trackingId);
    }
    
    public PagedResponse<TrackingResponse> listTrackings(UUID tenantId, UUID orderId, UUID fulfillmentId,
                                                         TrackingStatus status,
                                                         String carrier,
                                                         String trackingNumber,
                                                         LocalDateTime from,
                                                         LocalDateTime to,
                                                         int page, int size, String sort) {
        Fulfillment fulfillment = fulfillmentRepository.findById(fulfillmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Fulfillment not found: " + fulfillmentId));
        
        if (!fulfillment.getOrgId().equals(tenantId)) {
            throw new BadRequestException("Fulfillment tenant mismatch");
        }
        if (!fulfillment.getOrderId().equals(orderId)) {
            throw new BadRequestException("Fulfillment does not belong to the specified order");
        }
        
        Pageable pageable = createPageable(page, size, sort);
        
        Page<Tracking> trackingPage = trackingRepository.searchTrackings(
                fulfillmentId, status, carrier, trackingNumber, from, to, pageable
        );
        
        List<TrackingResponse> responses = trackingPage.getContent().stream()
                .filter(t -> t.getOrgId().equals(tenantId))
                .map(this::toResponse)
                .collect(Collectors.toList());
        
        return new PagedResponse<>(
                responses,
                trackingPage.getNumber(),
                trackingPage.getSize(),
                trackingPage.getTotalElements()
        );
    }
    
    public PagedResponse<TrackingResponse> listTrackings(UUID orderId, UUID fulfillmentId,
                                                         TrackingStatus status,
                                                         String carrier,
                                                         String trackingNumber,
                                                         LocalDateTime from,
                                                         LocalDateTime to,
                                                         int page, int size, String sort) {
        Fulfillment fulfillment = fulfillmentRepository.findById(fulfillmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Fulfillment not found: " + fulfillmentId));
        
        if (!fulfillment.getOrderId().equals(orderId)) {
            throw new BadRequestException("Fulfillment does not belong to the specified order");
        }
        
        Pageable pageable = createPageable(page, size, sort);
        
        Page<Tracking> trackingPage = trackingRepository.searchTrackings(
                fulfillmentId, status, carrier, trackingNumber, from, to, pageable
        );
        
        List<TrackingResponse> responses = trackingPage.getContent().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
        
        return new PagedResponse<>(
                responses,
                trackingPage.getNumber(),
                trackingPage.getSize(),
                trackingPage.getTotalElements()
        );
    }
    
    private TrackingResponse toResponse(Tracking tracking) {
        TrackingResponse response = new TrackingResponse();
        response.setId(tracking.getId());
        response.setOrderId(tracking.getOrderId());
        response.setFulfillmentId(tracking.getFulfillmentId());
        response.setTrackingNumber(tracking.getTrackingNumber());
        response.setTrackingUrl(tracking.getTrackingUrl());
        response.setCarrier(tracking.getCarrier());
        response.setStatus(tracking.getStatus());
        response.setIsPrimary(tracking.getIsPrimary());
        response.setLastEventAt(tracking.getLastEventAt());
        response.setCreatedAt(tracking.getCreatedAt());
        response.setUpdatedAt(tracking.getUpdatedAt());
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

