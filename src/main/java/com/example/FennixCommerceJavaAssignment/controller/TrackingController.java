package com.example.FennixCommerceJavaAssignment.controller;

import com.example.FennixCommerceJavaAssignment.dto.*;
import com.example.FennixCommerceJavaAssignment.model.enums.TrackingStatus;
import com.example.FennixCommerceJavaAssignment.service.TrackingService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class TrackingController {
    
    private final TrackingService trackingService;
    
    public TrackingController(TrackingService trackingService) {
        this.trackingService = trackingService;
    }

    @PostMapping("/{tenantId}/orders/{orderId}/fulfillments/{fulfillmentId}/trackings")
    public ResponseEntity<TrackingResponse> createTracking(
            @PathVariable UUID tenantId,
            @PathVariable UUID orderId,
            @PathVariable UUID fulfillmentId,
            @Valid @RequestBody TrackingCreateRequest request) {
        TrackingResponse response = trackingService.createTracking(tenantId, orderId, fulfillmentId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{tenantId}/orders/{orderId}/fulfillments/{fulfillmentId}/trackings/{trackingId}")
    public ResponseEntity<TrackingResponse> getTrackingById(
            @PathVariable UUID tenantId,
            @PathVariable UUID orderId,
            @PathVariable UUID fulfillmentId,
            @PathVariable UUID trackingId) {
        TrackingResponse response = trackingService.getTrackingById(tenantId, orderId, fulfillmentId, trackingId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{tenantId}/orders/{orderId}/fulfillments/{fulfillmentId}/trackings/{trackingId}")
    public ResponseEntity<TrackingResponse> updateTracking(
            @PathVariable UUID tenantId,
            @PathVariable UUID orderId,
            @PathVariable UUID fulfillmentId,
            @PathVariable UUID trackingId,
            @Valid @RequestBody TrackingUpdateRequest request) {
        TrackingResponse response = trackingService.updateTracking(tenantId, orderId, fulfillmentId, trackingId, request);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{tenantId}/orders/{orderId}/fulfillments/{fulfillmentId}/trackings/{trackingId}")
    public ResponseEntity<TrackingResponse> patchTracking(
            @PathVariable UUID tenantId,
            @PathVariable UUID orderId,
            @PathVariable UUID fulfillmentId,
            @PathVariable UUID trackingId,
            @Valid @RequestBody TrackingPatchRequest request) {
        TrackingResponse response = trackingService.patchTracking(tenantId, orderId, fulfillmentId, trackingId, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{tenantId}/orders/{orderId}/fulfillments/{fulfillmentId}/trackings/{trackingId}")
    public ResponseEntity<Void> deleteTracking(
            @PathVariable UUID tenantId,
            @PathVariable UUID orderId,
            @PathVariable UUID fulfillmentId,
            @PathVariable UUID trackingId) {
        trackingService.deleteTracking(tenantId, orderId, fulfillmentId, trackingId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{tenantId}/orders/{orderId}/fulfillments/{fulfillmentId}/trackings")
    public ResponseEntity<PagedResponse<TrackingResponse>> listTrackings(
            @PathVariable UUID tenantId,
            @PathVariable UUID orderId,
            @PathVariable UUID fulfillmentId,
            @RequestParam(required = false) TrackingStatus status,
            @RequestParam(required = false) String carrier,
            @RequestParam(required = false) String trackingNumber,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size,
            @RequestParam(defaultValue = "updatedAt,desc") String sort) {
        
        PagedResponse<TrackingResponse> response = trackingService.listTrackings(
                tenantId, orderId, fulfillmentId, status, carrier, trackingNumber, from, to, page, size, sort
        );
        return ResponseEntity.ok(response);
    }

    @PostMapping("/orders/{orderId}/fulfillments/{fulfillmentId}/trackings")
    public ResponseEntity<TrackingResponse> createTrackingLegacy(
            @PathVariable UUID orderId,
            @PathVariable UUID fulfillmentId,
            @Valid @RequestBody TrackingCreateRequest request) {
        TrackingResponse response = trackingService.createTracking(orderId, fulfillmentId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}

