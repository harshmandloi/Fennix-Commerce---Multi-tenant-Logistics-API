package com.example.FennixCommerceJavaAssignment.model.entity;

import com.example.FennixCommerceJavaAssignment.model.enums.FulfillmentOverallStatus;
import com.example.FennixCommerceJavaAssignment.model.enums.FinancialStatus;
import com.example.FennixCommerceJavaAssignment.model.enums.OrderStatus;
import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "orders", uniqueConstraints = {
    @UniqueConstraint(name = "uk_order_external", columnNames = {"tenant_id", "store_id", "external_order_id"})
})
@Data
public class Order {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "order_id", columnDefinition = "BINARY(16)")
    private UUID id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tenant_id", nullable = false)
    private Organization organization;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "store_id", nullable = false)
    private Website website;
    
    @Column(name = "external_order_id", nullable = false, length = 128)
    private String externalOrderId;
    
    @Column(name = "external_order_number", length = 128)
    private String externalOrderNumber;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "order_status", nullable = false)
    private OrderStatus status = OrderStatus.CREATED;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "financial_status", nullable = false)
    private FinancialStatus financialStatus = FinancialStatus.UNKNOWN;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "fulfillment_status", nullable = false)
    private FulfillmentOverallStatus fulfillmentStatus = FulfillmentOverallStatus.UNKNOWN;
    
    @Column(name = "customer_email", length = 320)
    private String customerEmail;
    
    @Column(name = "order_total_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal orderTotal = BigDecimal.ZERO;
    
    @Column(name = "currency", length = 3)
    private String currency;
    
    @Column(name = "order_created_at")
    private LocalDateTime orderCreatedAt;
    
    @Column(name = "order_updated_at")
    private LocalDateTime orderUpdatedAt;
    
    @Column(name = "ingested_at", nullable = false, updatable = false)
    private LocalDateTime ingestedAt;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
    
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<OrderItem> orderItems = new ArrayList<>();
    
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<Fulfillment> fulfillments = new ArrayList<>();
    
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<Tracking> trackings = new ArrayList<>();
    
    @PrePersist
    protected void onCreate() {
        if (id == null) {
            id = UUID.randomUUID();
        }
        LocalDateTime now = LocalDateTime.now();
        createdAt = now;
        updatedAt = now;
        ingestedAt = now;
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    public UUID getOrgId() {
        return organization != null ? organization.getId() : null;
    }
    
    public UUID getWebsiteId() {
        return website != null ? website.getId() : null;
    }
}

