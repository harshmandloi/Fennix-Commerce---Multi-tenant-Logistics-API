package com.example.FennixCommerceJavaAssignment.controller;

import com.example.FennixCommerceJavaAssignment.dto.*;
import com.example.FennixCommerceJavaAssignment.model.enums.FulfillmentStatus;
import com.example.FennixCommerceJavaAssignment.service.FulfillmentService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class FulfillmentController {
    
    private final FulfillmentService fulfillmentService;
    
    public FulfillmentController(FulfillmentService fulfillmentService) {
        this.fulfillmentService = fulfillmentService;
    }

    @PostMapping("/{tenantId}/orders/{orderId}/fulfillments")
    public ResponseEntity<FulfillmentResponse> createFulfillment(@PathVariable UUID tenantId,
                                                                  @PathVariable UUID orderId,
                                                                  @Valid @RequestBody FulfillmentCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(fulfillmentService.createFulfillment(tenantId, orderId, request));
    }

    @GetMapping("/{tenantId}/orders/{orderId}/fulfillments/{fulfillmentId}")
    public ResponseEntity<FulfillmentResponse> getFulfillmentById(@PathVariable UUID tenantId,
                                                                   @PathVariable UUID orderId,
                                                                   @PathVariable UUID fulfillmentId) {
        FulfillmentResponse result = fulfillmentService.getFulfillmentById(tenantId, orderId, fulfillmentId);
        return ResponseEntity.ok(result);
    }

    @PutMapping("/{tenantId}/orders/{orderId}/fulfillments/{fulfillmentId}")
    public ResponseEntity<FulfillmentResponse> updateFulfillment(@PathVariable UUID tenantId,
                                                                  @PathVariable UUID orderId,
                                                                  @PathVariable UUID fulfillmentId,
                                                                  @Valid @RequestBody FulfillmentUpdateRequest request) {
        return ResponseEntity.ok(fulfillmentService.updateFulfillment(tenantId, orderId, fulfillmentId, request));
    }

    @PatchMapping("/{tenantId}/orders/{orderId}/fulfillments/{fulfillmentId}")
    public ResponseEntity<FulfillmentResponse> patchFulfillment(@PathVariable UUID tenantId,
                                                                @PathVariable UUID orderId,
                                                                @PathVariable UUID fulfillmentId,
                                                                @Valid @RequestBody FulfillmentPatchRequest request) {
        return ResponseEntity.ok(fulfillmentService.patchFulfillment(tenantId, orderId, fulfillmentId, request));
    }

    @DeleteMapping("/{tenantId}/orders/{orderId}/fulfillments/{fulfillmentId}")
    public ResponseEntity<Void> deleteFulfillment(@PathVariable UUID tenantId,
                                                  @PathVariable UUID orderId,
                                                  @PathVariable UUID fulfillmentId) {
        fulfillmentService.deleteFulfillment(tenantId, orderId, fulfillmentId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{tenantId}/orders/{orderId}/fulfillments")
    public ResponseEntity<PagedResponse<FulfillmentResponse>> listFulfillments(@PathVariable UUID tenantId,
                                                                                @PathVariable UUID orderId,
                                                                                @RequestParam(required = false) FulfillmentStatus status,
                                                                                @RequestParam(required = false) String carrier,
                                                                                @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
                                                                                @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
                                                                                @RequestParam(defaultValue = "0") int page,
                                                                                @RequestParam(defaultValue = "50") int size,
                                                                                @RequestParam(defaultValue = "updatedAt,desc") String sort) {
        PagedResponse<FulfillmentResponse> fulfillments = fulfillmentService.listFulfillments(
            tenantId, orderId, status, carrier, from, to, page, size, sort
        );
        return ResponseEntity.ok(fulfillments);
    }

    @GetMapping("/{tenantId}/orders/{orderId}/fulfillments/search")
    public ResponseEntity<PagedResponse<FulfillmentResponse>> searchFulfillmentsByExternal(@PathVariable UUID tenantId,
                                                                                             @PathVariable UUID orderId,
                                                                                             @RequestParam String externalFulfillmentId,
                                                                                             @RequestParam(defaultValue = "0") int page,
                                                                                             @RequestParam(defaultValue = "50") int size) {
        return ResponseEntity.ok(fulfillmentService.searchFulfillmentsByExternal(
            tenantId, orderId, externalFulfillmentId, page, size
        ));
    }

    @PostMapping("/orders/{orderId}/fulfillments/create")
    public ResponseEntity<FulfillmentResponse> createFulfillmentLegacy(@PathVariable UUID orderId,
                                                                        @Valid @RequestBody FulfillmentCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(fulfillmentService.createFulfillment(orderId, request));
    }
}

