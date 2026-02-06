package com.example.FennixCommerceJavaAssignment.controller;

import com.example.FennixCommerceJavaAssignment.dto.*;
import com.example.FennixCommerceJavaAssignment.model.enums.TrackingEventSource;
import com.example.FennixCommerceJavaAssignment.service.TrackingEventService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class TrackingEventController {
    
    private final TrackingEventService trackingEventService;
    
    public TrackingEventController(TrackingEventService trackingEventService) {
        this.trackingEventService = trackingEventService;
    }

    @PostMapping("/{tenantId}/orders/{orderId}/fulfillments/{fulfillmentId}/trackings/{trackingId}/events")
    public ResponseEntity<TrackingEventResponse> createTrackingEvent(
            @PathVariable UUID tenantId,
            @PathVariable UUID orderId,
            @PathVariable UUID fulfillmentId,
            @PathVariable UUID trackingId,
            @Valid @RequestBody TrackingEventCreateRequest request) {
        
        TrackingEventResponse response = trackingEventService.createTrackingEvent(
                tenantId, orderId, fulfillmentId, trackingId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{tenantId}/orders/{orderId}/fulfillments/{fulfillmentId}/trackings/{trackingId}/events/{eventId}")
    public ResponseEntity<TrackingEventResponse> getTrackingEventById(
            @PathVariable UUID tenantId,
            @PathVariable UUID orderId,
            @PathVariable UUID fulfillmentId,
            @PathVariable UUID trackingId,
            @PathVariable UUID eventId) {
        TrackingEventResponse response = trackingEventService.getTrackingEventById(
                tenantId, orderId, fulfillmentId, trackingId, eventId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{tenantId}/orders/{orderId}/fulfillments/{fulfillmentId}/trackings/{trackingId}/events")
    public ResponseEntity<PagedResponse<TrackingEventResponse>> listTrackingEvents(
            @PathVariable UUID tenantId,
            @PathVariable UUID orderId,
            @PathVariable UUID fulfillmentId,
            @PathVariable UUID trackingId,
            @RequestParam(required = false) TrackingEventSource source,
            @RequestParam(required = false) String eventCode,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size,
            @RequestParam(defaultValue = "eventTime,desc") String sort) {
        
        PagedResponse<TrackingEventResponse> response = trackingEventService.listTrackingEvents(
                tenantId, orderId, fulfillmentId, trackingId, source, eventCode, from, to, page, size, sort
        );
        return ResponseEntity.ok(response);
    }

    @PostMapping("/orders/{orderId}/fulfillments/{fulfillmentId}/trackings/{trackingId}/events")
    public ResponseEntity<TrackingEventResponse> createTrackingEventLegacy(
            @PathVariable UUID orderId,
            @PathVariable UUID fulfillmentId,
            @PathVariable UUID trackingId,
            @Valid @RequestBody TrackingEventCreateRequest request) {
        
        TrackingEventResponse response = trackingEventService.createTrackingEvent(
                orderId, fulfillmentId, trackingId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}

