package com.example.FennixCommerceJavaAssignment.model.entity;

import com.example.FennixCommerceJavaAssignment.model.enums.FulfillmentStatus;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "fulfillments", uniqueConstraints = {
    @UniqueConstraint(name = "uk_fulfillment_external", columnNames = {"tenant_id", "order_id", "external_fulfillment_id"})
})
@Data
public class Fulfillment {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "fulfillment_id", columnDefinition = "BINARY(16)")
    private UUID id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tenant_id", nullable = false)
    private Organization organization;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;
    
    @Column(name = "external_fulfillment_id", nullable = false, length = 128)
    private String externalFulfillmentId;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "fulfillment_status", nullable = false)
    private FulfillmentStatus status = FulfillmentStatus.UNKNOWN;
    
    @Column(name = "carrier", length = 64)
    private String carrier;
    
    @Column(name = "service_level", length = 64)
    private String serviceLevel;
    
    @Column(name = "shipped_at")
    private LocalDateTime shippedAt;
    
    @Column(name = "delivered_at")
    private LocalDateTime deliveredAt;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
    
    @OneToMany(mappedBy = "fulfillment", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<Tracking> trackings = new ArrayList<>();
    
    @PrePersist
    protected void onCreate() {
        if (id == null) {
            id = UUID.randomUUID();
        }
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    public UUID getOrgId() {
        return organization != null ? organization.getId() : null;
    }
    
    public UUID getOrderId() {
        return order != null ? order.getId() : null;
    }
}

