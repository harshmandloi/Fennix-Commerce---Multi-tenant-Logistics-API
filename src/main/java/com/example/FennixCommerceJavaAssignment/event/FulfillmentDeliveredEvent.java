package com.example.FennixCommerceJavaAssignment.event;

import com.example.FennixCommerceJavaAssignment.dto.FulfillmentResponse;
import org.springframework.context.ApplicationEvent;

import java.util.UUID;

public class FulfillmentDeliveredEvent extends ApplicationEvent {
    
    private final UUID fulfillmentId;
    private final UUID orderId;
    private final UUID orgId;
    private final FulfillmentResponse fulfillmentResponse;
    
    public FulfillmentDeliveredEvent(Object source, UUID fulfillmentId, UUID orderId, UUID orgId, FulfillmentResponse fulfillmentResponse) {
        super(source);
        this.fulfillmentId = fulfillmentId;
        this.orderId = orderId;
        this.orgId = orgId;
        this.fulfillmentResponse = fulfillmentResponse;
    }
    
    public UUID getFulfillmentId() {
        return fulfillmentId;
    }
    
    public UUID getOrderId() {
        return orderId;
    }
    
    public UUID getOrgId() {
        return orgId;
    }
    
    public FulfillmentResponse getFulfillmentResponse() {
        return fulfillmentResponse;
    }
}

