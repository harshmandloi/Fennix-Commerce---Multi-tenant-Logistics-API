package com.example.FennixCommerceJavaAssignment.controller;

import com.example.FennixCommerceJavaAssignment.config.TenantContext;
import com.example.FennixCommerceJavaAssignment.dto.OrderIngestionRequest;
import com.example.FennixCommerceJavaAssignment.dto.OrderResponse;
import com.example.FennixCommerceJavaAssignment.service.OrderIngestionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderIngestionController {
    
    private final OrderIngestionService orderIngestionService;
    
    public OrderIngestionController(OrderIngestionService orderIngestionService) {
        this.orderIngestionService = orderIngestionService;
    }

    @PostMapping("/ingest")
    public ResponseEntity<OrderResponse> ingestOrder(@Valid @RequestBody OrderIngestionRequest request) {
        UUID tenantId = TenantContext.extractTenantIdFromHeader();
        OrderResponse response = orderIngestionService.ingestOrder(request, tenantId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/tenants/{tenantId}/ingest")
    public ResponseEntity<OrderResponse> ingestOrderWithTenantInPath(
            @PathVariable UUID tenantId,
            @Valid @RequestBody OrderIngestionRequest request) {
        OrderResponse response = orderIngestionService.ingestOrder(request, tenantId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}

