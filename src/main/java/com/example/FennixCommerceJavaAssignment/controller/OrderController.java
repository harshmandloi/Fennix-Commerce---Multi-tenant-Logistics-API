package com.example.FennixCommerceJavaAssignment.controller;

import com.example.FennixCommerceJavaAssignment.dto.*;
import com.example.FennixCommerceJavaAssignment.model.enums.FulfillmentOverallStatus;
import com.example.FennixCommerceJavaAssignment.model.enums.FinancialStatus;
import com.example.FennixCommerceJavaAssignment.model.enums.OrderStatus;
import com.example.FennixCommerceJavaAssignment.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class OrderController {
    
    private final OrderService orderService;
    
    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }
    
    @PostMapping("/{tenantId}/orders")
    public OrderResponse createOrder(@PathVariable UUID tenantId, @Valid @RequestBody OrderCreateRequest request) {
        return orderService.create(tenantId, request);
    }
    
    @GetMapping("/{tenantId}/orders/{orderId}")
    public ResponseEntity<OrderResponse> getOrderById(@PathVariable UUID tenantId, @PathVariable UUID orderId) {
        OrderResponse result = orderService.getOrderById(tenantId, orderId);
        return ResponseEntity.ok(result);
    }
    
    @PutMapping("/{tenantId}/orders/{orderId}")
    public ResponseEntity<OrderResponse> updateOrder(@PathVariable UUID tenantId,
                                                    @PathVariable UUID orderId,
                                                    @Valid @RequestBody OrderUpdateRequest request) {
        if (!request.getOrgId().equals(tenantId)) {
            throw new com.example.FennixCommerceJavaAssignment.exception.BadRequestException(
                "Tenant ID mismatch");
        }
        return ResponseEntity.ok(orderService.updateOrder(tenantId, orderId, request));
    }
    
    @PatchMapping("/{tenantId}/orders/{orderId}")
    public ResponseEntity<OrderResponse> patchOrder(@PathVariable UUID tenantId,
                                                   @PathVariable UUID orderId,
                                                   @Valid @RequestBody OrderPatchRequest request) {
        OrderResponse updated = orderService.patchOrder(tenantId, orderId, request);
        return ResponseEntity.ok(updated);
    }
    
    @DeleteMapping("/{tenantId}/orders/{orderId}")
    public ResponseEntity<Void> deleteOrder(@PathVariable UUID tenantId, @PathVariable UUID orderId) {
        orderService.deleteOrder(tenantId, orderId);
        return ResponseEntity.noContent().build();
    }
    
    @GetMapping("/{tenantId}/orders")
    public ResponseEntity<PagedResponse<OrderResponse>> searchOrders(@PathVariable UUID tenantId,
                                                                      @RequestParam(required = false) UUID websiteId,
                                                                      @RequestParam(required = false) OrderStatus status,
                                                                      @RequestParam(required = false) FinancialStatus financialStatus,
                                                                      @RequestParam(required = false) FulfillmentOverallStatus fulfillmentStatus,
                                                                      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
                                                                      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
                                                                      @RequestParam(defaultValue = "0") int page,
                                                                      @RequestParam(defaultValue = "50") int size,
                                                                      @RequestParam(defaultValue = "updatedAt,desc") String sort) {
        PagedResponse<OrderResponse> orders = orderService.searchOrders(
            tenantId, websiteId, status, financialStatus, fulfillmentStatus, from, to, page, size, sort
        );
        return ResponseEntity.ok(orders);
    }
    
    @GetMapping("/{tenantId}/orders/search")
    public ResponseEntity<PagedResponse<OrderResponse>> searchOrdersByExternal(@PathVariable UUID tenantId,
                                                                              @RequestParam(required = false) UUID websiteId,
                                                                              @RequestParam(required = false) String externalOrderId,
                                                                              @RequestParam(required = false) String externalOrderNumber,
                                                                              @RequestParam(defaultValue = "0") int page,
                                                                              @RequestParam(defaultValue = "50") int size) {
        return ResponseEntity.ok(orderService.searchOrdersByExternal(
            tenantId, websiteId, externalOrderId, externalOrderNumber, page, size
        ));
    }
    
    @PostMapping("/orders/create")
    public ResponseEntity<OrderResponse> createOrderLegacy(@Valid @RequestBody OrderCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.createOrder(request));
    }
    
    @GetMapping("/orders/{orderId}")
    public ResponseEntity<OrderResponse> getOrderByIdLegacy(@PathVariable UUID orderId) {
        return ResponseEntity.ok(orderService.getOrderById(orderId));
    }
}

