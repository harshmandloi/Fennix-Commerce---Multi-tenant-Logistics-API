package com.example.FennixCommerceJavaAssignment.config;

import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;
import java.util.UUID;

public class TenantContext {
    
    private static final String TENANT_ID_HEADER = "X-Tenant-Id";
    private static final ThreadLocal<UUID> tenantIdHolder = new ThreadLocal<>();

    public static UUID extractTenantIdFromHeader() {
        RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();
        if (requestAttributes instanceof ServletRequestAttributes) {
            HttpServletRequest request = ((ServletRequestAttributes) requestAttributes).getRequest();
            String tenantIdHeader = request.getHeader(TENANT_ID_HEADER);
            
            if (tenantIdHeader != null && !tenantIdHeader.trim().isEmpty()) {
                try {
                    return UUID.fromString(tenantIdHeader.trim());
                } catch (IllegalArgumentException e) {
                    throw new IllegalArgumentException("Invalid tenant ID format in header: " + tenantIdHeader);
                }
            }
        }

        UUID tenantId = tenantIdHolder.get();
        if (tenantId == null) {
            throw new IllegalStateException("Tenant ID not found in header (X-Tenant-Id) or thread context");
        }
        return tenantId;
    }

    public static void setTenantId(UUID tenantId) {
        tenantIdHolder.set(tenantId);
    }

    public static UUID getTenantId() {
        return tenantIdHolder.get();
    }

    public static void clear() {
        tenantIdHolder.remove();
    }
}

