package com.example.FennixCommerceJavaAssignment.repository;

import com.example.FennixCommerceJavaAssignment.model.entity.OrderItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, UUID> {
    
    @Query("SELECT oi FROM OrderItem oi WHERE oi.order.id = :orderId")
    List<OrderItem> findByOrderId(@Param("orderId") UUID orderId);
    
    @Query("SELECT oi FROM OrderItem oi WHERE oi.order.id = :orderId")
    Page<OrderItem> findByOrderId(@Param("orderId") UUID orderId, Pageable pageable);
    
    @Query("SELECT oi FROM OrderItem oi WHERE oi.organization.id = :orgId AND oi.order.id = :orderId")
    List<OrderItem> findByOrgIdAndOrderId(@Param("orgId") UUID orgId, @Param("orderId") UUID orderId);
    
    @Query("SELECT oi FROM OrderItem oi WHERE oi.organization.id = :orgId AND oi.order.id = :orderId AND oi.lineItemId = :lineItemId")
    Optional<OrderItem> findByNaturalKey(
            @Param("orgId") UUID orgId,
            @Param("orderId") UUID orderId,
            @Param("lineItemId") String lineItemId
    );
    
    @Query("SELECT oi FROM OrderItem oi WHERE oi.organization.id = :orgId AND oi.order.id = :orderId")
    Page<OrderItem> findByOrgIdAndOrderId(
            @Param("orgId") UUID orgId,
            @Param("orderId") UUID orderId,
            Pageable pageable
    );
    
    void deleteByOrderId(UUID orderId);
}

