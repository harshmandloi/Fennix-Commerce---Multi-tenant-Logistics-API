package com.example.FennixCommerceJavaAssignment.repository;

import com.example.FennixCommerceJavaAssignment.model.entity.Website;
import com.example.FennixCommerceJavaAssignment.model.enums.Platform;
import com.example.FennixCommerceJavaAssignment.model.enums.WebsiteStatus;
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
public interface WebsiteRepository extends JpaRepository<Website, UUID> {
    
    Optional<Website> findByOrganizationIdAndCode(UUID orgId, String code);
    
    @Query("SELECT w FROM Website w WHERE w.organization.id = :orgId AND " +
           "(:status IS NULL OR w.status = :status) AND " +
           "(:platform IS NULL OR w.platform = :platform) AND " +
           "(:code IS NULL OR w.code = :code) AND " +
           "(:domain IS NULL OR w.domain = :domain) AND " +
           "(:from IS NULL OR w.createdAt >= :from) AND " +
           "(:to IS NULL OR w.createdAt <= :to)")
    Page<Website> searchWebsites(
            @Param("orgId") UUID orgId,
            @Param("status") WebsiteStatus status,
            @Param("platform") Platform platform,
            @Param("code") String code,
            @Param("domain") String domain,
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to,
            Pageable pageable
    );
}

