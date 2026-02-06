package com.example.FennixCommerceJavaAssignment.event;

import com.example.FennixCommerceJavaAssignment.dto.OrderResponse;
import org.springframework.context.ApplicationEvent;

import java.util.UUID;

public class OrderUpdatedEvent extends ApplicationEvent {
    
    private final UUID orderId;
    private final UUID orgId;
    private final OrderResponse orderResponse;
    private final String updateType; 
    
    public OrderUpdatedEvent(Object source, UUID orderId, UUID orgId, OrderResponse orderResponse, String updateType) {
        super(source);
        this.orderId = orderId;
        this.orgId = orgId;
        this.orderResponse = orderResponse;
        this.updateType = updateType;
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
    
    public String getUpdateType() {
        return updateType;
    }
}

