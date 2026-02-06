package com.example.FennixCommerceJavaAssignment.service;

import com.example.FennixCommerceJavaAssignment.dto.*;
import com.example.FennixCommerceJavaAssignment.exception.BadRequestException;
import com.example.FennixCommerceJavaAssignment.exception.ResourceNotFoundException;
import com.example.FennixCommerceJavaAssignment.model.entity.Fulfillment;
import com.example.FennixCommerceJavaAssignment.model.entity.Order;
import com.example.FennixCommerceJavaAssignment.model.enums.FulfillmentStatus;
import com.example.FennixCommerceJavaAssignment.event.FulfillmentCreatedEvent;
import com.example.FennixCommerceJavaAssignment.event.FulfillmentDeliveredEvent;
import com.example.FennixCommerceJavaAssignment.event.FulfillmentShippedEvent;
import com.example.FennixCommerceJavaAssignment.repository.FulfillmentRepository;
import com.example.FennixCommerceJavaAssignment.repository.OrderRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class FulfillmentService {
    
    private final FulfillmentRepository fulfillmentRepository;
    private final OrderRepository orderRepository;
    private final ApplicationEventPublisher eventPublisher;
    
    public FulfillmentService(FulfillmentRepository fulfillmentRepository,
                             OrderRepository orderRepository,
                             ApplicationEventPublisher eventPublisher) {
        this.fulfillmentRepository = fulfillmentRepository;
        this.orderRepository = orderRepository;
        this.eventPublisher = eventPublisher;
    }

    public FulfillmentResponse create(UUID tenantId, UUID orderId, FulfillmentCreateRequest request) {
        return createFulfillment(tenantId, orderId, request);
    }

    public FulfillmentResponse createFulfillment(UUID tenantId, UUID orderId, FulfillmentCreateRequest request) {
        Order order = orderRepository.findByIdWithItems(tenantId, orderId)
            .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));

        if (!order.getOrgId().equals(tenantId)) {
            throw new BadRequestException("Tenant mismatch");
        }
        
        return createFulfillmentForOrder(order, request);
    }

    public FulfillmentResponse createFulfillment(UUID orderId, FulfillmentCreateRequest request) {
        Order o = orderRepository.findById(orderId)
            .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));
        return createFulfillmentForOrder(o, request);
    }

    private FulfillmentResponse createFulfillmentForOrder(Order order, FulfillmentCreateRequest request) {
        Fulfillment fulfillment = fulfillmentRepository.findByNaturalKey(
            order.getId(),
            order.getOrgId(),
            request.getExternalFulfillmentId()
        ).orElse(new Fulfillment());
        
        fulfillment.setOrder(order);
        fulfillment.setOrganization(order.getOrganization());
        fulfillment.setExternalFulfillmentId(request.getExternalFulfillmentId());
        
        if (request.getStatus() != null) {
            fulfillment.setStatus(request.getStatus());
        } else if (fulfillment.getId() == null) {
            fulfillment.setStatus(FulfillmentStatus.UNKNOWN);
        }
        if (request.getCarrier() != null) {
            fulfillment.setCarrier(request.getCarrier());
        }
        if (request.getServiceLevel() != null) {
            fulfillment.setServiceLevel(request.getServiceLevel());
        }
        if (request.getShippedAt() != null) {
            fulfillment.setShippedAt(request.getShippedAt());
        }
        if (request.getDeliveredAt() != null) {
            fulfillment.setDeliveredAt(request.getDeliveredAt());
        }

        boolean isNew = fulfillment.getId() == null;
        if (isNew) {
            order.getFulfillments().add(fulfillment);
        }
        
        Fulfillment saved = fulfillmentRepository.save(fulfillment);
        FulfillmentResponse result = toResponse(saved);
        
        if (isNew) {
            eventPublisher.publishEvent(new FulfillmentCreatedEvent(
                this, saved.getId(), order.getId(), order.getOrgId(), result));
        }
        
        checkAndPublishStatusEvents(saved, result, order.getId());
        
        return result;
    }

    public Fulfillment createFulfillment(UUID tenantId, UUID orderId, String externalFulfillmentId) {
        Order order = orderRepository.findByIdWithItems(tenantId, orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));

        if (!order.getOrgId().equals(tenantId)) {
            throw new BadRequestException("Order does not belong to the specified tenant");
        }
        
        Fulfillment fulfillment = new Fulfillment();
        fulfillment.setOrganization(order.getOrganization());
        fulfillment.setOrder(order);
        fulfillment.setExternalFulfillmentId(externalFulfillmentId);
        fulfillment.setStatus(FulfillmentStatus.UNKNOWN);

        order.getFulfillments().add(fulfillment);
        
        return fulfillmentRepository.save(fulfillment);
    }

    @Cacheable(value = "fulfillments", key = "#fulfillmentId")
    public FulfillmentResponse getFulfillmentById(UUID tenantId, UUID orderId, UUID fulfillmentId) {
        Fulfillment fulfillment = fulfillmentRepository.findById(fulfillmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Fulfillment not found: " + fulfillmentId));

        if (!fulfillment.getOrgId().equals(tenantId)) {
            throw new BadRequestException("Fulfillment does not belong to the specified tenant");
        }
        if (!fulfillment.getOrderId().equals(orderId)) {
            throw new BadRequestException("Fulfillment does not belong to the specified order");
        }
        
        return toResponse(fulfillment);
    }

    @Cacheable(value = "fulfillments", key = "#fulfillmentId")
    public FulfillmentResponse getFulfillmentById(UUID orderId, UUID fulfillmentId) {
        Fulfillment fulfillment = fulfillmentRepository.findById(fulfillmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Fulfillment not found: " + fulfillmentId));
        
        if (!fulfillment.getOrderId().equals(orderId)) {
            throw new BadRequestException("Fulfillment does not belong to the specified order");
        }
        
        return toResponse(fulfillment);
    }

    @CacheEvict(value = "fulfillments", key = "#fulfillmentId")
    public FulfillmentResponse updateFulfillment(UUID tenantId, UUID orderId, UUID fulfillmentId, FulfillmentUpdateRequest request) {
        Fulfillment fulfillment = fulfillmentRepository.findById(fulfillmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Fulfillment not found: " + fulfillmentId));

        if (!fulfillment.getOrgId().equals(tenantId)) {
            throw new BadRequestException("Fulfillment does not belong to the specified tenant");
        }
        if (!fulfillment.getOrderId().equals(orderId)) {
            throw new BadRequestException("Fulfillment does not belong to the specified order");
        }
        
        return updateFulfillmentInternal(fulfillment, request, orderId);
    }

    @CacheEvict(value = "fulfillments", key = "#fulfillmentId")
    public FulfillmentResponse updateFulfillment(UUID orderId, UUID fulfillmentId, FulfillmentUpdateRequest request) {
        Fulfillment fulfillment = fulfillmentRepository.findById(fulfillmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Fulfillment not found: " + fulfillmentId));
        
        if (!fulfillment.getOrderId().equals(orderId)) {
            throw new BadRequestException("Fulfillment does not belong to the specified order");
        }
        
        return updateFulfillmentInternal(fulfillment, request, orderId);
    }

    private FulfillmentResponse updateFulfillmentInternal(Fulfillment fulfillment, FulfillmentUpdateRequest request, UUID orderId) {
        fulfillment.setExternalFulfillmentId(request.getExternalFulfillmentId());
        fulfillment.setStatus(request.getStatus() != null ? request.getStatus() : fulfillment.getStatus());
        fulfillment.setCarrier(request.getCarrier());
        fulfillment.setServiceLevel(request.getServiceLevel());
        fulfillment.setShippedAt(request.getShippedAt());
        fulfillment.setDeliveredAt(request.getDeliveredAt());
        
        Fulfillment savedFulfillment = fulfillmentRepository.save(fulfillment);
        FulfillmentResponse response = toResponse(savedFulfillment);
        
        checkAndPublishStatusEvents(savedFulfillment, response, orderId);
        
        return response;
    }
    
    @CacheEvict(value = "fulfillments", key = "#fulfillmentId")
    public FulfillmentResponse patchFulfillment(UUID tenantId, UUID orderId, UUID fulfillmentId, FulfillmentPatchRequest request) {
        Fulfillment fulfillment = fulfillmentRepository.findById(fulfillmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Fulfillment not found: " + fulfillmentId));
        
        if (!fulfillment.getOrgId().equals(tenantId)) {
            throw new BadRequestException("Fulfillment tenant mismatch");
        }
        if (!fulfillment.getOrderId().equals(orderId)) {
            throw new BadRequestException("Fulfillment does not belong to the specified order");
        }
        if (request.getStatus() != null) {
            fulfillment.setStatus(request.getStatus());
        }
        if (request.getCarrier() != null) {
            fulfillment.setCarrier(request.getCarrier());
        }
        if (request.getServiceLevel() != null) {
            fulfillment.setServiceLevel(request.getServiceLevel());
        }
        if (request.getShippedAt() != null) {
            fulfillment.setShippedAt(request.getShippedAt());
        }
        if (request.getDeliveredAt() != null) {
            fulfillment.setDeliveredAt(request.getDeliveredAt());
        }
        
        Fulfillment savedFulfillment = fulfillmentRepository.save(fulfillment);
        FulfillmentResponse response = toResponse(savedFulfillment);
        
        checkAndPublishStatusEvents(savedFulfillment, response, orderId);
        
        return response;
    }
    
    @CacheEvict(value = "fulfillments", key = "#fulfillmentId")
    public FulfillmentResponse patchFulfillment(UUID orderId, UUID fulfillmentId, FulfillmentPatchRequest request) {
        Fulfillment fulfillment = fulfillmentRepository.findById(fulfillmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Fulfillment not found: " + fulfillmentId));
        
        if (!fulfillment.getOrderId().equals(orderId)) {
            throw new BadRequestException("Fulfillment does not belong to the specified order");
        }
        if (request.getStatus() != null) {
            fulfillment.setStatus(request.getStatus());
        }
        if (request.getCarrier() != null) {
            fulfillment.setCarrier(request.getCarrier());
        }
        if (request.getServiceLevel() != null) {
            fulfillment.setServiceLevel(request.getServiceLevel());
        }
        if (request.getShippedAt() != null) {
            fulfillment.setShippedAt(request.getShippedAt());
        }
        if (request.getDeliveredAt() != null) {
            fulfillment.setDeliveredAt(request.getDeliveredAt());
        }
        
        Fulfillment savedFulfillment = fulfillmentRepository.save(fulfillment);
        FulfillmentResponse response = toResponse(savedFulfillment);
        
        checkAndPublishStatusEvents(savedFulfillment, response, orderId);
        
        return response;
    }
    
    private void checkAndPublishStatusEvents(Fulfillment fulfillment, FulfillmentResponse response, UUID orderId) {
        if (fulfillment.getStatus() == FulfillmentStatus.SHIPPED) {
            eventPublisher.publishEvent(new FulfillmentShippedEvent(
                this, fulfillment.getId(), orderId, fulfillment.getOrgId(), 
                response, fulfillment.getCarrier(), "TRACK-" + fulfillment.getId().toString().substring(0, 8)));
        } else if (fulfillment.getStatus() == FulfillmentStatus.DELIVERED) {
            eventPublisher.publishEvent(new FulfillmentDeliveredEvent(
                this, fulfillment.getId(), orderId, fulfillment.getOrgId(), response));
        }
    }
    
    @CacheEvict(value = "fulfillments", key = "#fulfillmentId")
    public void deleteFulfillment(UUID tenantId, UUID orderId, UUID fulfillmentId) {
        Fulfillment fulfillment = fulfillmentRepository.findById(fulfillmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Fulfillment not found: " + fulfillmentId));
        
        if (!fulfillment.getOrgId().equals(tenantId)) {
            throw new BadRequestException("Fulfillment tenant mismatch");
        }
        if (!fulfillment.getOrderId().equals(orderId)) {
            throw new BadRequestException("Fulfillment does not belong to the specified order");
        }
        
        fulfillmentRepository.deleteById(fulfillmentId);
    }
    
    @CacheEvict(value = "fulfillments", key = "#fulfillmentId")
    public void deleteFulfillment(UUID orderId, UUID fulfillmentId) {
        Fulfillment fulfillment = fulfillmentRepository.findById(fulfillmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Fulfillment not found: " + fulfillmentId));
        
        if (!fulfillment.getOrderId().equals(orderId)) {
            throw new BadRequestException("Fulfillment does not belong to the specified order");
        }
        
        fulfillmentRepository.deleteById(fulfillmentId);
    }
    
    public PagedResponse<FulfillmentResponse> listFulfillments(UUID tenantId, UUID orderId,
                                                              FulfillmentStatus status,
                                                              String carrier,
                                                              LocalDateTime from,
                                                              LocalDateTime to,
                                                              int page, int size, String sort) {
        Pageable pageable = createPageable(page, size, sort);
        
        Page<Fulfillment> fulfillmentPage = fulfillmentRepository.searchFulfillments(
                orderId, status, carrier, from, to, pageable
        );
        
        List<FulfillmentResponse> responses = fulfillmentPage.getContent().stream()
                .filter(f -> f.getOrgId().equals(tenantId))
                .map(this::toResponse)
                .collect(Collectors.toList());
        
        return new PagedResponse<>(
                responses,
                fulfillmentPage.getNumber(),
                fulfillmentPage.getSize(),
                fulfillmentPage.getTotalElements()
        );
    }
    
    public PagedResponse<FulfillmentResponse> listFulfillments(UUID orderId,
                                                              FulfillmentStatus status,
                                                              String carrier,
                                                              LocalDateTime from,
                                                              LocalDateTime to,
                                                              int page, int size, String sort) {
        Pageable pageable = createPageable(page, size, sort);
        
        Page<Fulfillment> fulfillmentPage = fulfillmentRepository.searchFulfillments(
                orderId, status, carrier, from, to, pageable
        );
        
        List<FulfillmentResponse> responses = fulfillmentPage.getContent().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
        
        return new PagedResponse<>(
                responses,
                fulfillmentPage.getNumber(),
                fulfillmentPage.getSize(),
                fulfillmentPage.getTotalElements()
        );
    }
    
    public PagedResponse<FulfillmentResponse> searchFulfillmentsByExternal(UUID tenantId, UUID orderId,
                                                                           String externalFulfillmentId,
                                                                           int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        
        Page<Fulfillment> fulfillmentPage = fulfillmentRepository.searchFulfillmentsByExternal(
                orderId, externalFulfillmentId, pageable
        );
        
        List<FulfillmentResponse> responses = fulfillmentPage.getContent().stream()
                .filter(f -> f.getOrgId().equals(tenantId))
                .map(this::toResponse)
                .collect(Collectors.toList());
        
        return new PagedResponse<>(
                responses,
                fulfillmentPage.getNumber(),
                fulfillmentPage.getSize(),
                fulfillmentPage.getTotalElements()
        );
    }
    
    public PagedResponse<FulfillmentResponse> searchFulfillmentsByExternal(UUID orderId,
                                                                           String externalFulfillmentId,
                                                                           int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        
        Page<Fulfillment> fulfillmentPage = fulfillmentRepository.searchFulfillmentsByExternal(
                orderId, externalFulfillmentId, pageable
        );
        
        List<FulfillmentResponse> responses = fulfillmentPage.getContent().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
        
        return new PagedResponse<>(
                responses,
                fulfillmentPage.getNumber(),
                fulfillmentPage.getSize(),
                fulfillmentPage.getTotalElements()
        );
    }
    
    private FulfillmentResponse toResponse(Fulfillment fulfillment) {
        FulfillmentResponse response = new FulfillmentResponse();
        response.setId(fulfillment.getId());
        response.setOrderId(fulfillment.getOrderId());
        response.setExternalFulfillmentId(fulfillment.getExternalFulfillmentId());
        response.setStatus(fulfillment.getStatus());
        response.setCarrier(fulfillment.getCarrier());
        response.setServiceLevel(fulfillment.getServiceLevel());
        response.setShippedAt(fulfillment.getShippedAt());
        response.setDeliveredAt(fulfillment.getDeliveredAt());
        response.setCreatedAt(fulfillment.getCreatedAt());
        response.setUpdatedAt(fulfillment.getUpdatedAt());
        return response;
    }
    
    private Pageable createPageable(int page, int size, String sort) {
        Sort sortObj = Sort.by(Sort.Direction.DESC, "updatedAt");
        if (sort != null && !sort.isEmpty() && sort.contains(",")) {
            String[] parts = sort.split(",");
            if (parts.length == 2) {
                Sort.Direction direction = "asc".equalsIgnoreCase(parts[1]) 
                    ? Sort.Direction.ASC 
                    : Sort.Direction.DESC;
                sortObj = Sort.by(direction, parts[0]);
            }
        }
        return PageRequest.of(page, size, sortObj);
    }
}

