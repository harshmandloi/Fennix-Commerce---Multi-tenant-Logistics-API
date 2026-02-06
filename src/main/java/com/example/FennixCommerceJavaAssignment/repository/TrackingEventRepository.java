package com.example.FennixCommerceJavaAssignment.repository;

import com.example.FennixCommerceJavaAssignment.model.entity.TrackingEvent;
import com.example.FennixCommerceJavaAssignment.model.enums.TrackingEventSource;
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
public interface TrackingEventRepository extends JpaRepository<TrackingEvent, UUID> {
    
    Optional<TrackingEvent> findByOrganizationIdAndEventHash(UUID orgId, String eventHash);
    
    @Query("SELECT te FROM TrackingEvent te WHERE te.tracking.id = :trackingId AND " +
           "(:source IS NULL OR te.source = :source) AND " +
           "(:eventCode IS NULL OR te.eventCode = :eventCode) AND " +
           "(:from IS NULL OR te.eventTime >= :from) AND " +
           "(:to IS NULL OR te.eventTime <= :to)")
    Page<TrackingEvent> searchTrackingEvents(
            @Param("trackingId") UUID trackingId,
            @Param("source") TrackingEventSource source,
            @Param("eventCode") String eventCode,
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to,
            Pageable pageable
    );
    
    Page<TrackingEvent> findByTrackingIdOrderByEventTimeDesc(UUID trackingId, Pageable pageable);
}

