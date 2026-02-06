package com.example.FennixCommerceJavaAssignment.repository;

import com.example.FennixCommerceJavaAssignment.model.entity.Organization;
import com.example.FennixCommerceJavaAssignment.model.enums.OrgStatus;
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
public interface OrganizationRepository extends JpaRepository<Organization, UUID> {
    
    Optional<Organization> findByName(String name);
    
    @Query("SELECT o FROM Organization o WHERE " +
           "(:status IS NULL OR o.status = :status) AND " +
           "(:name IS NULL OR LOWER(o.name) LIKE LOWER(CONCAT('%', :name, '%'))) AND " +
           "(:from IS NULL OR o.createdAt >= :from) AND " +
           "(:to IS NULL OR o.createdAt <= :to)")
    Page<Organization> searchOrganizations(
            @Param("status") OrgStatus status,
            @Param("name") String name,
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to,
            Pageable pageable
    );
}

