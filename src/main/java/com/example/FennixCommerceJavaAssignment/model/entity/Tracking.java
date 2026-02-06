package com.example.FennixCommerceJavaAssignment.model.entity;

import com.example.FennixCommerceJavaAssignment.model.enums.TrackingStatus;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "tracking")
@Data
public class Tracking {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "tracking_id", columnDefinition = "BINARY(16)")
    private UUID id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tenant_id", nullable = false)
    private Organization organization;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fulfillment_id", nullable = false)
    private Fulfillment fulfillment;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;
    
    @Column(name = "tracking_number", nullable = false, length = 128)
    private String trackingNumber;
    
    @Column(name = "tracking_url", length = 1024)
    private String trackingUrl;
    
    @Column(name = "carrier", length = 64)
    private String carrier;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "tracking_status", nullable = false)
    private TrackingStatus status = TrackingStatus.UNKNOWN;
    
    @Column(name = "is_primary", nullable = false)
    private Boolean isPrimary = false;
    
    @Column(name = "last_event_at")
    private LocalDateTime lastEventAt;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
    
    @OneToMany(mappedBy = "tracking", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<TrackingEvent> trackingEvents = new ArrayList<>();
    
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
    
    public UUID getFulfillmentId() {
        return fulfillment != null ? fulfillment.getId() : null;
    }
    
    public UUID getOrderId() {
        return order != null ? order.getId() : null;
    }
}

