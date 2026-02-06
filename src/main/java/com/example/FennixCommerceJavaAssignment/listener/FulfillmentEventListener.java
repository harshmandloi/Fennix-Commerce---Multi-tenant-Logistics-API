package com.example.FennixCommerceJavaAssignment.listener;

import com.example.FennixCommerceJavaAssignment.event.FulfillmentCreatedEvent;
import com.example.FennixCommerceJavaAssignment.event.FulfillmentDeliveredEvent;
import com.example.FennixCommerceJavaAssignment.event.FulfillmentShippedEvent;
import com.example.FennixCommerceJavaAssignment.model.entity.Order;
import com.example.FennixCommerceJavaAssignment.repository.OrderRepository;
import com.example.FennixCommerceJavaAssignment.service.EmailService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class FulfillmentEventListener {

    private static final Logger logger = LoggerFactory.getLogger(FulfillmentEventListener.class);

    @Autowired(required = false)
    private EmailService emailService;

    @Autowired(required = false)
    private OrderRepository orderRepository;

    @Async("eventTaskExecutor")
    @EventListener
    public void handleFulfillmentCreated(FulfillmentCreatedEvent event) {
        logger.info("Fulfillment Created Event Received - Fulfillment ID: {}, Order ID: {}, External ID: {}", 
            event.getFulfillmentId(), 
            event.getOrderId(),
            event.getFulfillmentResponse().getExternalFulfillmentId());
        
        try {
            Thread.sleep(100);
            logger.info("Fulfillment Created Event Processed Successfully - Fulfillment ID: {}", event.getFulfillmentId());
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.error("Error processing Fulfillment Created Event", e);
        }
    }

    @Async("eventTaskExecutor")
    @EventListener
    public void handleFulfillmentShipped(FulfillmentShippedEvent event) {
        logger.info("Fulfillment Shipped Event Received - Fulfillment ID: {}, Carrier: {}, Tracking: {}", 
            event.getFulfillmentId(), 
            event.getCarrier(),
            event.getTrackingNumber());
        
        try {
            Thread.sleep(150);
            logger.info("Fulfillment Shipped Event Processed Successfully - Fulfillment ID: {}", event.getFulfillmentId());
            
            if (emailService != null && orderRepository != null) {
                Optional<Order> orderOpt = orderRepository.findById(event.getOrderId());
                if (orderOpt.isPresent() && orderOpt.get().getCustomerEmail() != null) {
                    emailService.sendShippingNotification(
                        orderOpt.get().getCustomerEmail(),
                        event.getOrderId(),
                        event.getFulfillmentId(),
                        event.getCarrier(),
                        event.getTrackingNumber()
                    );
                }
            }
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.error("Error processing Fulfillment Shipped Event", e);
        }
    }

    @Async("eventTaskExecutor")
    @EventListener
    public void handleFulfillmentDelivered(FulfillmentDeliveredEvent event) {
        logger.info("Fulfillment Delivered Event Received - Fulfillment ID: {}, Order ID: {}", 
            event.getFulfillmentId(), 
            event.getOrderId());
        
        try {
            Thread.sleep(100);
            logger.info("Fulfillment Delivered Event Processed Successfully - Fulfillment ID: {}", event.getFulfillmentId());
            
            if (emailService != null && orderRepository != null) {
                Optional<Order> orderOpt = orderRepository.findById(event.getOrderId());
                if (orderOpt.isPresent() && orderOpt.get().getCustomerEmail() != null) {
                    emailService.sendDeliveryNotification(
                        orderOpt.get().getCustomerEmail(),
                        event.getOrderId(),
                        event.getFulfillmentId()
                    );
                }
            }
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.error("Error processing Fulfillment Delivered Event", e);
        }
    }
}

