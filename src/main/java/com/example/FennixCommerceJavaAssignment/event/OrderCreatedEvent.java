package com.example.FennixCommerceJavaAssignment.event;

import com.example.FennixCommerceJavaAssignment.dto.OrderResponse;
import org.springframework.context.ApplicationEvent;

import java.util.UUID;

public class OrderCreatedEvent extends ApplicationEvent {
    
    private final UUID orderId;
    private final UUID orgId;
    private final OrderResponse orderResponse;
    
    public OrderCreatedEvent(Object source, UUID orderId, UUID orgId, OrderResponse orderResponse) {
        super(source);
        this.orderId = orderId;
        this.orgId = orgId;
        this.orderResponse = orderResponse;
    }
    
    public UUID getOrderId() {
        return orderId;
    }
    
    public UUID getOrgId() {
        return orgId;
    }
    
    public OrderResponse getOrderResponse() {
        return orderResponse;
    }
}

