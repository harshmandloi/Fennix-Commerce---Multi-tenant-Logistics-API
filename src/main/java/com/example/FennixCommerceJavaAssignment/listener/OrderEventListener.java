package com.example.FennixCommerceJavaAssignment.listener;

import com.example.FennixCommerceJavaAssignment.event.OrderCreatedEvent;
import com.example.FennixCommerceJavaAssignment.event.OrderDeletedEvent;
import com.example.FennixCommerceJavaAssignment.event.OrderUpdatedEvent;
import com.example.FennixCommerceJavaAssignment.service.EmailService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
public class OrderEventListener {

    private static final Logger logger = LoggerFactory.getLogger(OrderEventListener.class);

    @Autowired(required = false)
    private EmailService emailService;

    @Async("eventTaskExecutor")
    @EventListener
    public void handleOrderCreated(OrderCreatedEvent event) {
        logger.info("Order Created Event Received - Order ID: {}, Org ID: {}, External Order ID: {}", 
            event.getOrderId(), 
            event.getOrgId(),
            event.getOrderResponse().getExternalOrderId());
        
        try {
            Thread.sleep(100);
            logger.info("Order Created Event Processed Successfully - Order ID: {}", event.getOrderId());
            
            if (emailService != null && event.getOrderResponse().getCustomerEmail() != null) {
                emailService.sendOrderCreatedNotification(
                    event.getOrderResponse().getCustomerEmail(),
                    event.getOrderId(),
                    event.getOrderResponse().getExternalOrderId(),
                    event.getOrderResponse().getOrderTotal() != null ? event.getOrderResponse().getOrderTotal().toString() : "0.00",
                    event.getOrderResponse().getCurrency() != null ? event.getOrderResponse().getCurrency() : "USD"
                );
            }
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.error("Error processing Order Created Event", e);
        }
    }

    @Async("eventTaskExecutor")
    @EventListener
    public void handleOrderUpdated(OrderUpdatedEvent event) {
        logger.info("Order Updated Event Received - Order ID: {}, Update Type: {}", 
            event.getOrderId(), 
            event.getUpdateType());
        
        try {
            Thread.sleep(50);
            logger.info("Order Updated Event Processed Successfully - Order ID: {}", event.getOrderId());
            
            if (emailService != null && event.getOrderResponse().getCustomerEmail() != null) {
                emailService.sendOrderUpdatedNotification(
                    event.getOrderResponse().getCustomerEmail(),
                    event.getOrderId(),
                    event.getOrderResponse().getExternalOrderId(),
                    event.getUpdateType()
                );
            }
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.error("Error processing Order Updated Event", e);
        }
    }

    @Async("eventTaskExecutor")
    @EventListener
    public void handleOrderDeleted(OrderDeletedEvent event) {
        logger.info("Order Deleted Event Received - Order ID: {}, Org ID: {}", 
            event.getOrderId(), 
            event.getOrgId());
        
        try {
            Thread.sleep(50);
            logger.info("Order Deleted Event Processed Successfully - Order ID: {}", event.getOrderId());
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.error("Error processing Order Deleted Event", e);
        }
    }
}

