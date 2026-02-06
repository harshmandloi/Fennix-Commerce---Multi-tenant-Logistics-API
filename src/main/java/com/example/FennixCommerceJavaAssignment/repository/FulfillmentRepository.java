package com.example.FennixCommerceJavaAssignment.repository;

import com.example.FennixCommerceJavaAssignment.model.entity.Fulfillment;
import com.example.FennixCommerceJavaAssignment.model.enums.FulfillmentStatus;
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
public interface FulfillmentRepository extends JpaRepository<Fulfillment, UUID> {
    
    @Query("SELECT f FROM Fulfillment f WHERE f.order.id = :orderId AND " +
           "f.organization.id = :orgId AND f.externalFulfillmentId = :externalFulfillmentId")
    Optional<Fulfillment> findByNaturalKey(
            @Param("orderId") UUID orderId,
            @Param("orgId") UUID orgId,
            @Param("externalFulfillmentId") String externalFulfillmentId
    );
    
    @Query("SELECT f FROM Fulfillment f WHERE f.order.id = :orderId AND " +
           "(:status IS NULL OR f.status = :status) AND " +
           "(:carrier IS NULL OR f.carrier = :carrier) AND " +
           "(:from IS NULL OR f.updatedAt >= :from) AND " +
           "(:to IS NULL OR f.updatedAt <= :to)")
    Page<Fulfillment> searchFulfillments(
            @Param("orderId") UUID orderId,
            @Param("status") FulfillmentStatus status,
            @Param("carrier") String carrier,
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to,
            Pageable pageable
    );
    
    @Query("SELECT f FROM Fulfillment f WHERE f.order.id = :orderId AND " +
           "f.externalFulfillmentId = :externalFulfillmentId")
    Page<Fulfillment> searchFulfillmentsByExternal(
            @Param("orderId") UUID orderId,
            @Param("externalFulfillmentId") String externalFulfillmentId,
            Pageable pageable
    );
}

