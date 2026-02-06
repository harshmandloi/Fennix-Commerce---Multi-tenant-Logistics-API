package com.example.FennixCommerceJavaAssignment.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class EmailService {

    private static final Logger logger = LoggerFactory.getLogger(EmailService.class);

    @Autowired(required = false)
    private JavaMailSender mailSender;

    @Value("${spring.mail.enabled:false}")
    private boolean emailEnabled;

    @Value("${spring.mail.from:noreply@fennixcommerce.com}")
    private String fromEmail;

    @Async("eventTaskExecutor")
    public void sendOrderCreatedNotification(String customerEmail, UUID orderId, String externalOrderId, String orderTotal, String currency) {
        if (!emailEnabled || mailSender == null) {
            logger.debug("Email notifications disabled or mail sender not configured. Skipping order created email.");
            return;
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(customerEmail);
            message.setSubject("Order Confirmation - " + externalOrderId);
            message.setText(buildOrderCreatedEmailBody(orderId, externalOrderId, orderTotal, currency));
            
            mailSender.send(message);
            logger.info("Order created email sent successfully to: {}", customerEmail);
        } catch (Exception e) {
            logger.error("Failed to send order created email to: {}", customerEmail, e);
        }
    }

    @Async("eventTaskExecutor")
    public void sendOrderUpdatedNotification(String customerEmail, UUID orderId, String externalOrderId, String updateType) {
        if (!emailEnabled || mailSender == null) {
            logger.debug("Email notifications disabled or mail sender not configured. Skipping order updated email.");
            return;
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(customerEmail);
            message.setSubject("Order Updated - " + externalOrderId);
            message.setText(buildOrderUpdatedEmailBody(orderId, externalOrderId, updateType));
            
            mailSender.send(message);
            logger.info("Order updated email sent successfully to: {}", customerEmail);
        } catch (Exception e) {
            logger.error("Failed to send order updated email to: {}", customerEmail, e);
        }
    }

    @Async("eventTaskExecutor")
    public void sendShippingNotification(String customerEmail, UUID orderId, UUID fulfillmentId, String carrier, String trackingNumber) {
        if (!emailEnabled || mailSender == null) {
            logger.debug("Email notifications disabled or mail sender not configured. Skipping shipping email.");
            return;
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(customerEmail);
            message.setSubject("Your Order Has Shipped!");
            message.setText(buildShippingEmailBody(orderId, fulfillmentId, carrier, trackingNumber));
            
            mailSender.send(message);
            logger.info("Shipping notification email sent successfully to: {}", customerEmail);
        } catch (Exception e) {
            logger.error("Failed to send shipping notification email to: {}", customerEmail, e);
        }
    }

    @Async("eventTaskExecutor")
    public void sendDeliveryNotification(String customerEmail, UUID orderId, UUID fulfillmentId) {
        if (!emailEnabled || mailSender == null) {
            logger.debug("Email notifications disabled or mail sender not configured. Skipping delivery email.");
            return;
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(customerEmail);
            message.setSubject("Your Order Has Been Delivered!");
            message.setText(buildDeliveryEmailBody(orderId, fulfillmentId));
            
            mailSender.send(message);
            logger.info("Delivery notification email sent successfully to: {}", customerEmail);
        } catch (Exception e) {
            logger.error("Failed to send delivery notification email to: {}", customerEmail, e);
        }
    }

    private String buildOrderCreatedEmailBody(UUID orderId, String externalOrderId, String orderTotal, String currency) {
        return String.format(
            "Dear Customer,\n\n" +
            "Thank you for your order!\n\n" +
            "Order Details:\n" +
            "Order ID: %s\n" +
            "External Order ID: %s\n" +
            "Total Amount: %s %s\n\n" +
            "We have received your order and will process it shortly.\n\n" +
            "Best regards,\n" +
            "Fennix Commerce Team",
            orderId, externalOrderId, orderTotal, currency
        );
    }

    private String buildOrderUpdatedEmailBody(UUID orderId, String externalOrderId, String updateType) {
        return String.format(
            "Dear Customer,\n\n" +
            "Your order has been updated.\n\n" +
            "Order Details:\n" +
            "Order ID: %s\n" +
            "External Order ID: %s\n" +
            "Update Type: %s\n\n" +
            "Please check your order status for more details.\n\n" +
            "Best regards,\n" +
            "Fennix Commerce Team",
            orderId, externalOrderId, updateType
        );
    }

    private String buildShippingEmailBody(UUID orderId, UUID fulfillmentId, String carrier, String trackingNumber) {
        return String.format(
            "Dear Customer,\n\n" +
            "Great news! Your order has been shipped.\n\n" +
            "Order Details:\n" +
            "Order ID: %s\n" +
            "Fulfillment ID: %s\n" +
            "Carrier: %s\n" +
            "Tracking Number: %s\n\n" +
            "You can track your shipment using the tracking number above.\n\n" +
            "Best regards,\n" +
            "Fennix Commerce Team",
            orderId, fulfillmentId, carrier, trackingNumber
        );
    }

    private String buildDeliveryEmailBody(UUID orderId, UUID fulfillmentId) {
        return String.format(
            "Dear Customer,\n\n" +
            "Your order has been successfully delivered!\n\n" +
            "Order Details:\n" +
            "Order ID: %s\n" +
            "Fulfillment ID: %s\n\n" +
            "We hope you enjoy your purchase. If you have any questions, please don't hesitate to contact us.\n\n" +
            "Thank you for shopping with us!\n\n" +
            "Best regards,\n" +
            "Fennix Commerce Team",
            orderId, fulfillmentId
        );
    }
}

