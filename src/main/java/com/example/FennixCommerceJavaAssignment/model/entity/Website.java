package com.example.FennixCommerceJavaAssignment.model.entity;

import com.example.FennixCommerceJavaAssignment.model.enums.Platform;
import com.example.FennixCommerceJavaAssignment.model.enums.WebsiteStatus;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "store")
@Data
public class Website {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "store_id", columnDefinition = "BINARY(16)")
    private UUID id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tenant_id", nullable = false)
    private Organization organization;
    
    @Column(name = "store_code", nullable = false, length = 100)
    private String code;
    
    @Column(name = "store_name", nullable = false)
    private String name;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Platform platform = Platform.OTHER;
    
    @Column(name = "domain")
    private String domain;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private WebsiteStatus status = WebsiteStatus.ACTIVE;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
    
    @OneToMany(mappedBy = "website", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<Order> orders = new ArrayList<>();
    
    @PrePersist
    protected void onCreate() {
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
}

