package com.example.FennixCommerceJavaAssignment.event;

import com.example.FennixCommerceJavaAssignment.dto.FulfillmentResponse;
import org.springframework.context.ApplicationEvent;

import java.util.UUID;

public class FulfillmentShippedEvent extends ApplicationEvent {
    
    private final UUID fulfillmentId;
    private final UUID orderId;
    private final UUID orgId;
    private final FulfillmentResponse fulfillmentResponse;
    private final String carrier;
    private final String trackingNumber;
    
    public FulfillmentShippedEvent(Object source, UUID fulfillmentId, UUID orderId, UUID orgId, 
                                  FulfillmentResponse fulfillmentResponse, String carrier, String trackingNumber) {
        super(source);
        this.fulfillmentId = fulfillmentId;
        this.orderId = orderId;
        this.orgId = orgId;
        this.fulfillmentResponse = fulfillmentResponse;
        this.carrier = carrier;
        this.trackingNumber = trackingNumber;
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
    
    public String getCarrier() {
        return carrier;
    }
    
    public String getTrackingNumber() {
        return trackingNumber;
    }
}

