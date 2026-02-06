package com.example.FennixCommerceJavaAssignment.repository;

import com.example.FennixCommerceJavaAssignment.model.entity.Tracking;
import com.example.FennixCommerceJavaAssignment.model.enums.TrackingStatus;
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
public interface TrackingRepository extends JpaRepository<Tracking, UUID> {
    
    Optional<Tracking> findByOrganizationIdAndTrackingNumber(UUID orgId, String trackingNumber);
    
    Optional<Tracking> findByFulfillmentIdAndTrackingNumber(UUID fulfillmentId, String trackingNumber);
    
    @Query("SELECT t FROM Tracking t WHERE t.fulfillment.id = :fulfillmentId AND " +
           "(:status IS NULL OR t.status = :status) AND " +
           "(:carrier IS NULL OR t.carrier = :carrier) AND " +
           "(:trackingNumber IS NULL OR t.trackingNumber LIKE %:trackingNumber%) AND " +
           "(:from IS NULL OR t.createdAt >= :from) AND " +
           "(:to IS NULL OR t.createdAt <= :to)")
    Page<Tracking> searchTrackings(
            @Param("fulfillmentId") UUID fulfillmentId,
            @Param("status") TrackingStatus status,
            @Param("carrier") String carrier,
            @Param("trackingNumber") String trackingNumber,
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to,
            Pageable pageable
    );
    
    Page<Tracking> findByFulfillmentId(UUID fulfillmentId, Pageable pageable);
}

