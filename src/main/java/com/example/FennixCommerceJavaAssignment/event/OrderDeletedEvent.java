package com.example.FennixCommerceJavaAssignment.event;

import org.springframework.context.ApplicationEvent;

import java.util.UUID;

public class OrderDeletedEvent extends ApplicationEvent {
    
    private final UUID orderId;
    private final UUID orgId;
    
    public OrderDeletedEvent(Object source, UUID orderId, UUID orgId) {
        super(source);
        this.orderId = orderId;
        this.orgId = orgId;
    }
    
    public UUID getOrderId() {
        return orderId;
    }
    
    public UUID getOrgId() {
        return orgId;
    }
}

