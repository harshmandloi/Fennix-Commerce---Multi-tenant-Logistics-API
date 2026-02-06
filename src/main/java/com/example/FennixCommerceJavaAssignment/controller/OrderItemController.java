package com.example.FennixCommerceJavaAssignment.controller;

import com.example.FennixCommerceJavaAssignment.dto.OrderItemCreateRequest;
import com.example.FennixCommerceJavaAssignment.dto.OrderItemResponse;
import com.example.FennixCommerceJavaAssignment.dto.OrderItemUpdateRequest;
import com.example.FennixCommerceJavaAssignment.dto.PagedResponse;
import com.example.FennixCommerceJavaAssignment.service.OrderItemService;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/orders/{orderId}/items")
public class OrderItemController {
    
    private final OrderItemService orderItemService;
    
    public OrderItemController(OrderItemService orderItemService) {
        this.orderItemService = orderItemService;
    }
    
    @PostMapping
    public ResponseEntity<OrderItemResponse> createOrderItem(
            @PathVariable UUID orderId,
            @Valid @RequestBody OrderItemCreateRequest request) {
        OrderItemResponse response = orderItemService.createOrderItem(orderId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @GetMapping("/{orderItemId}")
    public ResponseEntity<OrderItemResponse> getOrderItemById(
            @PathVariable UUID orderId,
            @PathVariable UUID orderItemId) {
        OrderItemResponse response = orderItemService.getOrderItemById(orderId, orderItemId);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping
    public ResponseEntity<PagedResponse<OrderItemResponse>> getOrderItems(
            @PathVariable UUID orderId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size,
            @RequestParam(defaultValue = "createdAt,desc") String sort) {
        
        String[] sortParams = sort.split(",");
        Sort.Direction direction = sortParams.length > 1 && "asc".equalsIgnoreCase(sortParams[1])
                ? Sort.Direction.ASC : Sort.Direction.DESC;
        Sort sortObj = Sort.by(direction, sortParams[0]);
        Pageable pageable = PageRequest.of(page, size, sortObj);
        
        var pageResult = orderItemService.getOrderItemsByOrderId(orderId, pageable);
        PagedResponse<OrderItemResponse> response = new PagedResponse<OrderItemResponse>(
                pageResult.getContent(),
                pageResult.getNumber(),
                pageResult.getSize(),
                pageResult.getTotalElements()
        );
        
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/{orderItemId}")
    public ResponseEntity<OrderItemResponse> updateOrderItem(
            @PathVariable UUID orderId,
            @PathVariable UUID orderItemId,
            @Valid @RequestBody OrderItemUpdateRequest request) {
        OrderItemResponse response = orderItemService.updateOrderItem(orderId, orderItemId, request);
        return ResponseEntity.ok(response);
    }
    
    @DeleteMapping("/{orderItemId}")
    public ResponseEntity<Void> deleteOrderItem(
            @PathVariable UUID orderId,
            @PathVariable UUID orderItemId) {
        orderItemService.deleteOrderItem(orderId, orderItemId);
        return ResponseEntity.noContent().build();
    }
}

