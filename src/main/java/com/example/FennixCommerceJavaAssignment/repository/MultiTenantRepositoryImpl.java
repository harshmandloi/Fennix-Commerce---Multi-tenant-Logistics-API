package com.example.FennixCommerceJavaAssignment.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public class MultiTenantRepositoryImpl {
    
    @PersistenceContext
    private EntityManager entityManager;

    public <T> List<T> findByTenantId(Class<T> entityClass, UUID tenantId) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<T> query = cb.createQuery(entityClass);
        Root<T> root = query.from(entityClass);

        Predicate tenantPredicate = null;
        try {
            
            tenantPredicate = cb.equal(root.get("organization").get("id"), tenantId);
        } catch (IllegalArgumentException e) {
            
            try {
                tenantPredicate = cb.equal(root.get("tenant").get("id"), tenantId);
            } catch (IllegalArgumentException e2) {
                
                try {
                    tenantPredicate = cb.equal(root.get("tenantId"), tenantId);
                } catch (IllegalArgumentException e3) {
                    
                    tenantPredicate = cb.equal(root.get("orgId"), tenantId);
                }
            }
        }
        
        query.where(tenantPredicate);
        TypedQuery<T> typedQuery = entityManager.createQuery(query);
        return typedQuery.getResultList();
    }

    public <T> T findByIdAndTenantId(Class<T> entityClass, UUID entityId, UUID tenantId) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<T> query = cb.createQuery(entityClass);
        Root<T> root = query.from(entityClass);
        
        Predicate idPredicate = cb.equal(root.get("id"), entityId);

        Predicate tenantPredicate = null;
        try {
            tenantPredicate = cb.equal(root.get("organization").get("id"), tenantId);
        } catch (IllegalArgumentException e) {
            try {
                tenantPredicate = cb.equal(root.get("tenant").get("id"), tenantId);
            } catch (IllegalArgumentException e2) {
                try {
                    tenantPredicate = cb.equal(root.get("tenantId"), tenantId);
                } catch (IllegalArgumentException e3) {
                    tenantPredicate = cb.equal(root.get("orgId"), tenantId);
                }
            }
        }
        
        query.where(cb.and(idPredicate, tenantPredicate));
        TypedQuery<T> typedQuery = entityManager.createQuery(query);
        List<T> results = typedQuery.getResultList();
        return results.isEmpty() ? null : results.get(0);
    }
}

