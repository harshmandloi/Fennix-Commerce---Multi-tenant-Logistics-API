package com.example.FennixCommerceJavaAssignment.model.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "order_items", indexes = {
    @Index(name = "idx_items_order", columnList = "order_id"),
    @Index(name = "idx_items_tenant", columnList = "tenant_id")
})
@Data
public class OrderItem {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "order_item_id", columnDefinition = "BINARY(16)")
    private UUID id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tenant_id", nullable = false)
    private Organization organization;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;
    
    @Column(name = "line_item_id", length = 128)
    private String lineItemId;
    
    @Column(name = "sku", length = 128)
    private String sku;
    
    @Column(name = "product_title", length = 512)
    private String productTitle;
    
    @Column(name = "quantity", nullable = false)
    private Integer quantity = 1;
    
    @Column(name = "unit_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPrice = BigDecimal.ZERO;
    
    @Column(name = "total_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalPrice = BigDecimal.ZERO;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @PrePersist
    protected void onCreate() {
        if (id == null) {
            id = UUID.randomUUID();
        }
        createdAt = LocalDateTime.now();
        
        if (totalPrice == null || totalPrice.compareTo(BigDecimal.ZERO) == 0) {
            if (unitPrice != null && quantity != null) {
                totalPrice = unitPrice.multiply(BigDecimal.valueOf(quantity));
            }
        }
    }
    
    public UUID getOrgId() {
        return organization != null ? organization.getId() : null;
    }
    
    public UUID getOrderId() {
        return order != null ? order.getId() : null;
    }
}

