package com.example.FennixCommerceJavaAssignment.model.entity;

import com.example.FennixCommerceJavaAssignment.model.enums.TrackingEventSource;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "tracking_events", uniqueConstraints = {
    @UniqueConstraint(name = "uk_event_hash", columnNames = {"tenant_id", "event_hash"})
})
@Data
public class TrackingEvent {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "tracking_event_id", columnDefinition = "BINARY(16)")
    private UUID id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tenant_id", nullable = false)
    private Organization organization;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tracking_id", nullable = false)
    private Tracking tracking;
    
    @Column(name = "event_time", nullable = false)
    private LocalDateTime eventTime;
    
    @Column(name = "event_code", nullable = false, length = 64)
    private String eventCode;
    
    @Column(name = "event_description", length = 512)
    private String eventDescription;
    
    @Column(name = "event_city", length = 128)
    private String eventCity;
    
    @Column(name = "event_state", length = 128)
    private String eventState;
    
    @Column(name = "event_country", length = 128)
    private String eventCountry;
    
    @Column(name = "event_zip", length = 32)
    private String eventZip;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "source", nullable = false)
    private TrackingEventSource source = TrackingEventSource.OTHER;
    
    @Column(name = "event_hash", nullable = false, length = 64)
    private String eventHash;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @PrePersist
    protected void onCreate() {
        if (id == null) {
            id = UUID.randomUUID();
        }
        createdAt = LocalDateTime.now();
    }
    
    public UUID getOrgId() {
        return organization != null ? organization.getId() : null;
    }
    
    public UUID getTrackingId() {
        return tracking != null ? tracking.getId() : null;
    }
}

