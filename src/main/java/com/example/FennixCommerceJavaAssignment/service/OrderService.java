package com.example.FennixCommerceJavaAssignment.service;

import com.example.FennixCommerceJavaAssignment.dto.*;
import com.example.FennixCommerceJavaAssignment.exception.BadRequestException;
import com.example.FennixCommerceJavaAssignment.exception.ResourceNotFoundException;
import com.example.FennixCommerceJavaAssignment.model.entity.Order;
import com.example.FennixCommerceJavaAssignment.model.entity.Organization;
import com.example.FennixCommerceJavaAssignment.model.entity.Website;
import com.example.FennixCommerceJavaAssignment.model.enums.FulfillmentOverallStatus;
import com.example.FennixCommerceJavaAssignment.model.enums.FinancialStatus;
import com.example.FennixCommerceJavaAssignment.model.enums.OrderStatus;
import com.example.FennixCommerceJavaAssignment.event.OrderCreatedEvent;
import com.example.FennixCommerceJavaAssignment.event.OrderDeletedEvent;
import com.example.FennixCommerceJavaAssignment.event.OrderUpdatedEvent;
import com.example.FennixCommerceJavaAssignment.repository.OrderRepository;
import com.example.FennixCommerceJavaAssignment.repository.OrganizationRepository;
import com.example.FennixCommerceJavaAssignment.repository.WebsiteRepository;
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
public class OrderService {
    
    private final OrderRepository orderRepository;
    private final OrganizationRepository organizationRepository;
    private final WebsiteRepository websiteRepository;
    private final ApplicationEventPublisher eventPublisher;
    private final OrderItemService orderItemService;
    
    public OrderService(OrderRepository orderRepository,
                       OrganizationRepository organizationRepository,
                       WebsiteRepository websiteRepository,
                       ApplicationEventPublisher eventPublisher,
                       OrderItemService orderItemService) {
        this.orderRepository = orderRepository;
        this.organizationRepository = organizationRepository;
        this.websiteRepository = websiteRepository;
        this.eventPublisher = eventPublisher;
        this.orderItemService = orderItemService;
    }

    public OrderResponse create(UUID tenantId, OrderCreateRequest request) {
        if (!request.getOrgId().equals(tenantId)) {
            throw new BadRequestException("Tenant ID mismatch");
        }
        return createOrder(request);
    }
    
    public OrderResponse createOrder(OrderCreateRequest request) {
        Organization org = getOrganizationById(request.getOrgId());
        Website website = getWebsiteById(request.getWebsiteId());
        
        if (!website.getOrgId().equals(request.getOrgId())) {
            throw new BadRequestException("Website org mismatch");
        }
        
        Order order = orderRepository.findByNaturalKey(
            request.getOrgId(),
            request.getWebsiteId(),
            request.getExternalOrderId()
        ).orElse(new Order());
        
        order.setOrganization(org);
        order.setWebsite(website);
        order.setExternalOrderId(request.getExternalOrderId());
        
        if (request.getExternalOrderNumber() != null) {
            order.setExternalOrderNumber(request.getExternalOrderNumber());
        }
        if (request.getStatus() != null) {
            order.setStatus(request.getStatus());
        } else if (order.getId() == null) {
            order.setStatus(OrderStatus.CREATED);
        }
        if (request.getFinancialStatus() != null) {
            order.setFinancialStatus(request.getFinancialStatus());
        } else if (order.getId() == null) {
            order.setFinancialStatus(FinancialStatus.UNKNOWN);
        }
        if (request.getFulfillmentStatus() != null) {
            order.setFulfillmentStatus(request.getFulfillmentStatus());
        } else if (order.getId() == null) {
            order.setFulfillmentStatus(FulfillmentOverallStatus.UNKNOWN);
        }
        if (request.getCustomerEmail() != null) {
            order.setCustomerEmail(request.getCustomerEmail());
        }
        if (request.getOrderTotal() != null) {
            order.setOrderTotal(request.getOrderTotal());
        } else if (order.getId() == null) {
            order.setOrderTotal(java.math.BigDecimal.ZERO);
        }
        if (request.getCurrency() != null) {
            order.setCurrency(request.getCurrency());
        }
        if (request.getOrderCreatedAt() != null) {
            order.setOrderCreatedAt(request.getOrderCreatedAt());
        }
        if (request.getOrderUpdatedAt() != null) {
            order.setOrderUpdatedAt(request.getOrderUpdatedAt());
        }
        
        Order saved = orderRepository.save(order);

        if (request.getOrderItems() != null && !request.getOrderItems().isEmpty()) {
            for (OrderItemCreateRequest item : request.getOrderItems()) {
                orderItemService.createOrderItem(saved.getId(), item);
            }
        }
        
        OrderResponse result = toResponse(saved);
        boolean isNew = order.getId() == null;
        if (isNew) {
            eventPublisher.publishEvent(new OrderCreatedEvent(this, saved.getId(), request.getOrgId(), result));
        }
        
        return result;
    }

    public OrderResponse getOrderById(UUID tenantId, UUID orderId) {
        Order order = orderRepository.findByIdWithItems(tenantId, orderId)
            .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));

        if (!order.getOrgId().equals(tenantId)) {
            throw new BadRequestException("Order tenant mismatch");
        }
        
        return toResponse(order);
    }

    public OrderResponse getOrderById(UUID orderId) {
        Order o = orderRepository.findById(orderId)
            .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));
        return toResponse(o);
    }

    @CacheEvict(value = "orders", key = "#orderId")
    public OrderResponse updateOrder(UUID tenantId, UUID orderId, OrderUpdateRequest request) {
        Order order = orderRepository.findByIdWithItems(tenantId, orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));

        if (!order.getOrgId().equals(tenantId)) {
            throw new BadRequestException("Order does not belong to the specified tenant");
        }
        
        if (!request.getOrgId().equals(tenantId)) {
            throw new BadRequestException("Tenant ID in path does not match orgId in request");
        }
        
        return updateOrderInternal(order, request);
    }

    private OrderResponse updateOrderInternal(Order order, OrderUpdateRequest request) {
        Organization org = getOrganizationById(request.getOrgId());
        Website website = getWebsiteById(request.getWebsiteId());
        
        if (!website.getOrgId().equals(request.getOrgId())) {
            throw new BadRequestException("Website does not belong to the specified organization");
        }
        order.setOrganization(org);
        order.setWebsite(website);
        order.setExternalOrderId(request.getExternalOrderId());
        order.setExternalOrderNumber(request.getExternalOrderNumber());
        if (request.getStatus() != null) {
            order.setStatus(request.getStatus());
        }
        if (request.getFinancialStatus() != null) {
            order.setFinancialStatus(request.getFinancialStatus());
        }
        if (request.getFulfillmentStatus() != null) {
            order.setFulfillmentStatus(request.getFulfillmentStatus());
        }
        order.setCustomerEmail(request.getCustomerEmail());
        if (request.getOrderTotal() != null) {
            order.setOrderTotal(request.getOrderTotal());
        }
        order.setCurrency(request.getCurrency());
        order.setOrderCreatedAt(request.getOrderCreatedAt());
        order.setOrderUpdatedAt(request.getOrderUpdatedAt());
        
        Order savedOrder = orderRepository.save(order);
        OrderResponse response = toResponse(savedOrder);
        
        eventPublisher.publishEvent(new OrderUpdatedEvent(this, savedOrder.getId(), request.getOrgId(), response, "FULL"));
        
        return response;
    }

    @CacheEvict(value = "orders", key = "#orderId")
    public OrderResponse updateOrder(UUID orderId, OrderUpdateRequest request) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));
        
        return updateOrderInternal(order, request);
    }

    @CacheEvict(value = "orders", key = "#orderId")
    public OrderResponse patchOrder(UUID tenantId, UUID orderId, OrderPatchRequest request) {
        Order order = orderRepository.findByIdWithItems(tenantId, orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));

        if (!order.getOrgId().equals(tenantId)) {
            throw new BadRequestException("Order does not belong to the specified tenant");
        }
        
        return patchOrderInternal(order, request);
    }

    private OrderResponse patchOrderInternal(Order order, OrderPatchRequest request) {
        if (request.getExternalOrderNumber() != null) {
            order.setExternalOrderNumber(request.getExternalOrderNumber());
        }
        if (request.getStatus() != null) {
            order.setStatus(request.getStatus());
        }
        if (request.getFinancialStatus() != null) {
            order.setFinancialStatus(request.getFinancialStatus());
        }
        if (request.getFulfillmentStatus() != null) {
            order.setFulfillmentStatus(request.getFulfillmentStatus());
        }
        if (request.getCustomerEmail() != null) {
            order.setCustomerEmail(request.getCustomerEmail());
        }
        if (request.getOrderTotal() != null) {
            order.setOrderTotal(request.getOrderTotal());
        }
        if (request.getCurrency() != null) {
            order.setCurrency(request.getCurrency());
        }
        if (request.getOrderCreatedAt() != null) {
            order.setOrderCreatedAt(request.getOrderCreatedAt());
        }
        if (request.getOrderUpdatedAt() != null) {
            order.setOrderUpdatedAt(request.getOrderUpdatedAt());
        }
        
        Order savedOrder = orderRepository.save(order);
        OrderResponse response = toResponse(savedOrder);
        
        eventPublisher.publishEvent(new OrderUpdatedEvent(this, savedOrder.getId(), savedOrder.getOrgId(), response, "PARTIAL"));
        
        return response;
    }

    @CacheEvict(value = "orders", key = "#orderId")
    public OrderResponse patchOrder(UUID orderId, OrderPatchRequest request) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));
        return patchOrderInternal(order, request);
    }

    @CacheEvict(value = "orders", key = "#orderId")
    public void deleteOrder(UUID tenantId, UUID orderId) {
        Order order = orderRepository.findByIdWithItems(tenantId, orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));

        if (!order.getOrgId().equals(tenantId)) {
            throw new BadRequestException("Order does not belong to the specified tenant");
        }
        
        UUID orgId = order.getOrgId();
        orderRepository.deleteById(orderId);
        
        eventPublisher.publishEvent(new OrderDeletedEvent(this, orderId, orgId));
    }

    @CacheEvict(value = "orders", key = "#orderId")
    public void deleteOrder(UUID orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));
        
        UUID orgId = order.getOrgId();
        orderRepository.deleteById(orderId);
        
        eventPublisher.publishEvent(new OrderDeletedEvent(this, orderId, orgId));
    }
    
    public PagedResponse<OrderResponse> searchOrders(UUID orgId, UUID websiteId,
                                                     OrderStatus status,
                                                     FinancialStatus financialStatus,
                                                     FulfillmentOverallStatus fulfillmentStatus,
                                                     LocalDateTime from,
                                                     LocalDateTime to,
                                                     int page, int size, String sort) {
        Pageable pageable = createPageable(page, size, sort);
        
        Page<Order> orderPage = orderRepository.searchOrders(
                orgId, websiteId, status, financialStatus, fulfillmentStatus, from, to, pageable
        );
        
        List<OrderResponse> responses = orderPage.getContent().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
        
        return new PagedResponse<>(
                responses,
                orderPage.getNumber(),
                orderPage.getSize(),
                orderPage.getTotalElements()
        );
    }
    
    public PagedResponse<OrderResponse> searchOrdersByExternal(UUID orgId, UUID websiteId,
                                                               String externalOrderId,
                                                               String externalOrderNumber,
                                                               int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        
        Page<Order> orderPage = orderRepository.searchOrdersByExternal(
                orgId, websiteId, externalOrderId, externalOrderNumber, pageable
        );
        
        List<OrderResponse> responses = orderPage.getContent().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
        
        return new PagedResponse<>(
                responses,
                orderPage.getNumber(),
                orderPage.getSize(),
                orderPage.getTotalElements()
        );
    }
    
    public OrderResponse toResponse(Order order) {
        OrderResponse response = new OrderResponse();
        response.setId(order.getId());
        response.setOrgId(order.getOrgId());
        response.setWebsiteId(order.getWebsiteId());
        response.setExternalOrderId(order.getExternalOrderId());
        response.setExternalOrderNumber(order.getExternalOrderNumber());
        response.setStatus(order.getStatus());
        response.setFinancialStatus(order.getFinancialStatus());
        response.setFulfillmentStatus(order.getFulfillmentStatus());
        response.setCustomerEmail(order.getCustomerEmail());
        response.setOrderTotal(order.getOrderTotal());
        response.setCurrency(order.getCurrency());
        response.setOrderCreatedAt(order.getOrderCreatedAt());
        response.setOrderUpdatedAt(order.getOrderUpdatedAt());
        response.setIngestedAt(order.getIngestedAt());
        response.setCreatedAt(order.getCreatedAt());
        response.setUpdatedAt(order.getUpdatedAt());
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
    
    @Cacheable(value = "organizations", key = "#orgId")
    private Organization getOrganizationById(UUID orgId) {
        return organizationRepository.findById(orgId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization not found: " + orgId));
    }
    
    @Cacheable(value = "websites", key = "#websiteId")
    private Website getWebsiteById(UUID websiteId) {
        return websiteRepository.findById(websiteId)
                .orElseThrow(() -> new ResourceNotFoundException("Website not found: " + websiteId));
    }
}

