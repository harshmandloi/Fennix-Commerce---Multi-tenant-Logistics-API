package com.example.FennixCommerceJavaAssignment.service;

import com.example.FennixCommerceJavaAssignment.dto.*;
import com.example.FennixCommerceJavaAssignment.exception.BadRequestException;
import com.example.FennixCommerceJavaAssignment.exception.ResourceNotFoundException;
import com.example.FennixCommerceJavaAssignment.model.entity.Tracking;
import com.example.FennixCommerceJavaAssignment.model.entity.TrackingEvent;
import com.example.FennixCommerceJavaAssignment.model.enums.TrackingEventSource;
import com.example.FennixCommerceJavaAssignment.repository.TrackingEventRepository;
import com.example.FennixCommerceJavaAssignment.repository.TrackingRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class TrackingEventService {
    
    private final TrackingEventRepository trackingEventRepository;
    private final TrackingRepository trackingRepository;
    
    public TrackingEventService(TrackingEventRepository trackingEventRepository,
                                TrackingRepository trackingRepository) {
        this.trackingEventRepository = trackingEventRepository;
        this.trackingRepository = trackingRepository;
    }
    
    public TrackingEventResponse createTrackingEvent(UUID tenantId, UUID orderId, UUID fulfillmentId, UUID trackingId,
                                                     TrackingEventCreateRequest request) {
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

        String eventHash = request.getEventHash();
        if (eventHash == null || eventHash.isEmpty()) {
            String hashInput = request.getEventCode() + 
                              (request.getEventTime() != null ? request.getEventTime().toString() : "") +
                              tracking.getTrackingNumber() + 
                              System.currentTimeMillis();
            eventHash = generateEventHash(hashInput);
        }
        
        if (trackingEventRepository.findByOrganizationIdAndEventHash(
                tracking.getOrgId(), eventHash).isPresent()) {
            return trackingEventRepository.findByOrganizationIdAndEventHash(
                    tracking.getOrgId(), eventHash)
                    .map(this::toResponse)
                    .orElse(null);
        }
        
        TrackingEvent event = new TrackingEvent();
        event.setTracking(tracking);
        event.setOrganization(tracking.getOrganization());
        event.setEventTime(request.getEventTime());
        event.setEventCode(request.getEventCode());
        event.setEventDescription(request.getEventDescription());
        event.setEventCity(request.getEventCity());
        event.setEventState(request.getEventState());
        event.setEventCountry(request.getEventCountry());
        event.setEventZip(request.getEventZip());
        event.setSource(request.getSource() != null ? request.getSource() : TrackingEventSource.OTHER);
        event.setEventHash(eventHash);
        
        TrackingEvent saved = trackingEventRepository.save(event);
        
        updateTrackingLastEvent(saved);
        
        return toResponse(saved);
    }
    
    public TrackingEventResponse createTrackingEvent(UUID orderId, UUID fulfillmentId, UUID trackingId,
                                                     TrackingEventCreateRequest request) {
        Tracking tracking = trackingRepository.findById(trackingId)
                .orElseThrow(() -> new ResourceNotFoundException("Tracking not found: " + trackingId));
        
        if (!tracking.getFulfillmentId().equals(fulfillmentId)) {
            throw new BadRequestException("Tracking does not belong to the specified fulfillment");
        }
        
        if (!tracking.getOrderId().equals(orderId)) {
            throw new BadRequestException("Tracking does not belong to the specified order");
        }

        String eventHash = request.getEventHash();
        if (eventHash == null || eventHash.isEmpty()) {
            String hashInput = request.getEventCode() + 
                              (request.getEventTime() != null ? request.getEventTime().toString() : "") +
                              tracking.getTrackingNumber() + 
                              System.currentTimeMillis();
            eventHash = generateEventHash(hashInput);
        }
        
        if (trackingEventRepository.findByOrganizationIdAndEventHash(
                tracking.getOrgId(), eventHash).isPresent()) {
            return trackingEventRepository.findByOrganizationIdAndEventHash(
                    tracking.getOrgId(), eventHash)
                    .map(this::toResponse)
                    .orElse(null);
        }
        
        TrackingEvent event = new TrackingEvent();
        event.setTracking(tracking);
        event.setOrganization(tracking.getOrganization());
        event.setEventTime(request.getEventTime());
        event.setEventCode(request.getEventCode());
        event.setEventDescription(request.getEventDescription());
        event.setEventCity(request.getEventCity());
        event.setEventState(request.getEventState());
        event.setEventCountry(request.getEventCountry());
        event.setEventZip(request.getEventZip());
        event.setSource(request.getSource() != null ? request.getSource() : TrackingEventSource.OTHER);
        event.setEventHash(eventHash);
        
        TrackingEvent saved = trackingEventRepository.save(event);
        
        updateTrackingLastEvent(saved);
        
        return toResponse(saved);
    }
    
    public TrackingEventResponse getTrackingEventById(UUID tenantId, UUID orderId, UUID fulfillmentId, UUID trackingId,
                                                      UUID eventId) {
        TrackingEvent event = trackingEventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Tracking event not found: " + eventId));
        
        if (!event.getOrgId().equals(tenantId)) {
            throw new BadRequestException("Tracking event tenant mismatch");
        }
        if (!event.getTrackingId().equals(trackingId)) {
            throw new BadRequestException("Tracking event does not belong to the specified tracking");
        }
        
        Tracking tracking = event.getTracking();
        if (!tracking.getFulfillmentId().equals(fulfillmentId)) {
            throw new BadRequestException("Tracking does not belong to the specified fulfillment");
        }
        if (!tracking.getOrderId().equals(orderId)) {
            throw new BadRequestException("Tracking does not belong to the specified order");
        }
        
        return toResponse(event);
    }
    
    public TrackingEventResponse getTrackingEventById(UUID orderId, UUID fulfillmentId, UUID trackingId,
                                                      UUID eventId) {
        TrackingEvent event = trackingEventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Tracking event not found: " + eventId));
        
        if (!event.getTrackingId().equals(trackingId)) {
            throw new BadRequestException("Tracking event does not belong to the specified tracking");
        }
        
        Tracking tracking = event.getTracking();
        if (!tracking.getFulfillmentId().equals(fulfillmentId)) {
            throw new BadRequestException("Tracking does not belong to the specified fulfillment");
        }
        
        if (!tracking.getOrderId().equals(orderId)) {
            throw new BadRequestException("Tracking does not belong to the specified order");
        }
        
        return toResponse(event);
    }
    
    public PagedResponse<TrackingEventResponse> listTrackingEvents(UUID tenantId, UUID orderId, UUID fulfillmentId, UUID trackingId,
                                                                    TrackingEventSource source,
                                                                    String eventCode,
                                                                    LocalDateTime from,
                                                                    LocalDateTime to,
                                                                    int page, int size, String sort) {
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
        
        Pageable pageable = createPageable(page, size, sort);
        
        Page<TrackingEvent> eventPage = trackingEventRepository.searchTrackingEvents(
                trackingId, source, eventCode, from, to, pageable
        );
        
        List<TrackingEventResponse> responses = eventPage.getContent().stream()
                .filter(e -> e.getOrgId().equals(tenantId))
                .map(this::toResponse)
                .collect(Collectors.toList());
        
        return new PagedResponse<>(
                responses,
                eventPage.getNumber(),
                eventPage.getSize(),
                eventPage.getTotalElements()
        );
    }
    
    public PagedResponse<TrackingEventResponse> listTrackingEvents(UUID orderId, UUID fulfillmentId, UUID trackingId,
                                                                    TrackingEventSource source,
                                                                    String eventCode,
                                                                    LocalDateTime from,
                                                                    LocalDateTime to,
                                                                    int page, int size, String sort) {
        Tracking tracking = trackingRepository.findById(trackingId)
                .orElseThrow(() -> new ResourceNotFoundException("Tracking not found: " + trackingId));
        
        if (!tracking.getFulfillmentId().equals(fulfillmentId)) {
            throw new BadRequestException("Tracking does not belong to the specified fulfillment");
        }
        
        if (!tracking.getOrderId().equals(orderId)) {
            throw new BadRequestException("Tracking does not belong to the specified order");
        }
        
        Pageable pageable = createPageable(page, size, sort);
        
        Page<TrackingEvent> eventPage = trackingEventRepository.searchTrackingEvents(
                trackingId, source, eventCode, from, to, pageable
        );
        
        List<TrackingEventResponse> responses = eventPage.getContent().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
        
        return new PagedResponse<>(
                responses,
                eventPage.getNumber(),
                eventPage.getSize(),
                eventPage.getTotalElements()
        );
    }
    
    private void updateTrackingLastEvent(TrackingEvent event) {
        Tracking tracking = event.getTracking();
        LocalDateTime eventTime = event.getEventTime();
        
        if (tracking.getLastEventAt() == null || eventTime.isAfter(tracking.getLastEventAt())) {
            tracking.setLastEventAt(eventTime);
            trackingRepository.save(tracking);
        }
    }
    
    public String generateEventHash(TrackingEventCreateRequest request) {
        try {
            String data = String.format("%s|%s|%s|%s|%s|%s|%s|%s|%s",
                    request.getEventTime(),
                    request.getEventCode(),
                    request.getEventDescription(),
                    request.getEventCity(),
                    request.getEventState(),
                    request.getEventCountry(),
                    request.getEventZip(),
                    request.getSource(),
                    UUID.randomUUID().toString());
            
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(data.getBytes(StandardCharsets.UTF_8));
            
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not available", e);
        }
    }
    
    private TrackingEventResponse toResponse(TrackingEvent event) {
        TrackingEventResponse response = new TrackingEventResponse();
        response.setId(event.getId());
        response.setTrackingId(event.getTrackingId());
        response.setEventTime(event.getEventTime());
        response.setEventCode(event.getEventCode());
        response.setEventDescription(event.getEventDescription());
        response.setEventCity(event.getEventCity());
        response.setEventState(event.getEventState());
        response.setEventCountry(event.getEventCountry());
        response.setEventZip(event.getEventZip());
        response.setSource(event.getSource());
        response.setEventHash(event.getEventHash());
        response.setCreatedAt(event.getCreatedAt());
        return response;
    }
    
    private Pageable createPageable(int page, int size, String sort) {
        Sort sortObj = Sort.by(Sort.Direction.DESC, "eventTime");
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
    
    private String generateEventHash(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            
            return String.valueOf(input.hashCode());
        }
    }
}

