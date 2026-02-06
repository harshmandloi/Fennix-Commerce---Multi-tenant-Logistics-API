package com.example.FennixCommerceJavaAssignment.repository;

import com.example.FennixCommerceJavaAssignment.model.entity.Order;
import com.example.FennixCommerceJavaAssignment.model.enums.FulfillmentOverallStatus;
import com.example.FennixCommerceJavaAssignment.model.enums.FinancialStatus;
import com.example.FennixCommerceJavaAssignment.model.enums.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface OrderRepository extends JpaRepository<Order, UUID> {
    
    @Query("SELECT o FROM Order o WHERE o.organization.id = :orgId AND " +
           "o.website.id = :websiteId AND o.externalOrderId = :externalOrderId")
    Optional<Order> findByNaturalKey(
            @Param("orgId") UUID orgId,
            @Param("websiteId") UUID websiteId,
            @Param("externalOrderId") String externalOrderId
    );
    
    @Query("SELECT o FROM Order o WHERE o.organization.id = :orgId AND " +
           "(:websiteId IS NULL OR o.website.id = :websiteId) AND " +
           "(:status IS NULL OR o.status = :status) AND " +
           "(:financialStatus IS NULL OR o.financialStatus = :financialStatus) AND " +
           "(:fulfillmentStatus IS NULL OR o.fulfillmentStatus = :fulfillmentStatus) AND " +
           "(:from IS NULL OR o.orderUpdatedAt >= :from) AND " +
           "(:to IS NULL OR o.orderUpdatedAt <= :to)")
    Page<Order> searchOrders(
            @Param("orgId") UUID orgId,
            @Param("websiteId") UUID websiteId,
            @Param("status") OrderStatus status,
            @Param("financialStatus") FinancialStatus financialStatus,
            @Param("fulfillmentStatus") FulfillmentOverallStatus fulfillmentStatus,
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to,
            Pageable pageable
    );
    
    @Query("SELECT o FROM Order o WHERE o.organization.id = :orgId AND " +
           "(:websiteId IS NULL OR o.website.id = :websiteId) AND " +
           "(:externalOrderId IS NULL OR o.externalOrderId = :externalOrderId) AND " +
           "(:externalOrderNumber IS NULL OR o.externalOrderNumber = :externalOrderNumber)")
    Page<Order> searchOrdersByExternal(
            @Param("orgId") UUID orgId,
            @Param("websiteId") UUID websiteId,
            @Param("externalOrderId") String externalOrderId,
            @Param("externalOrderNumber") String externalOrderNumber,
            Pageable pageable
    );

    @Query("SELECT o FROM Order o WHERE o.organization.id = :tenantId AND o.externalOrderId = :externalId")
    Optional<Order> findByTenantIdAndExternalOrderId(
            @Param("tenantId") UUID tenantId,
            @Param("externalId") String externalId
    );
    
    @Query("SELECT o FROM Order o JOIN FETCH o.orderItems WHERE o.organization.id = :tenantId AND o.id = :orderId")
    Optional<Order> findByIdWithItems(
            @Param("tenantId") UUID tenantId,
            @Param("orderId") UUID orderId
    );
    
    @Query("SELECT o FROM Order o JOIN FETCH o.orderItems JOIN FETCH o.fulfillments WHERE o.organization.id = :tenantId AND o.id = :orderId")
    Optional<Order> findByIdWithItemsAndFulfillments(
            @Param("tenantId") UUID tenantId,
            @Param("orderId") UUID orderId
    );
}

