package com.example.FennixCommerceJavaAssignment.service;

import com.example.FennixCommerceJavaAssignment.dto.OrderIngestionRequest;
import com.example.FennixCommerceJavaAssignment.dto.OrderResponse;
import com.example.FennixCommerceJavaAssignment.exception.BadRequestException;
import com.example.FennixCommerceJavaAssignment.exception.ResourceNotFoundException;
import com.example.FennixCommerceJavaAssignment.exception.TenantNotFoundException;
import com.example.FennixCommerceJavaAssignment.model.entity.Order;
import com.example.FennixCommerceJavaAssignment.model.entity.OrderItem;
import com.example.FennixCommerceJavaAssignment.model.entity.Organization;
import com.example.FennixCommerceJavaAssignment.model.entity.Website;
import com.example.FennixCommerceJavaAssignment.model.enums.FulfillmentOverallStatus;
import com.example.FennixCommerceJavaAssignment.model.enums.FinancialStatus;
import com.example.FennixCommerceJavaAssignment.model.enums.OrderStatus;
import com.example.FennixCommerceJavaAssignment.repository.OrderRepository;
import com.example.FennixCommerceJavaAssignment.repository.OrganizationRepository;
import com.example.FennixCommerceJavaAssignment.repository.WebsiteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class OrderIngestionService {
    
    private final OrderRepository orderRepository;
    private final OrganizationRepository organizationRepository;
    private final WebsiteRepository websiteRepository;
    private final OrderService orderService;
    
    public OrderIngestionService(OrderRepository orderRepository,
                                OrganizationRepository organizationRepository,
                                WebsiteRepository websiteRepository,
                                OrderService orderService) {
        this.orderRepository = orderRepository;
        this.organizationRepository = organizationRepository;
        this.websiteRepository = websiteRepository;
        this.orderService = orderService;
    }

    public OrderResponse ingestOrder(OrderIngestionRequest request, UUID tenantId) {
        
        Organization org = validateTenant(tenantId);

        validateOrderData(request);

        Optional<Order> existing = orderRepository.findByTenantIdAndExternalOrderId(
                tenantId, request.getExternalOrderId());
        
        if (existing.isPresent()) {
            return updateExistingOrder(existing.get(), request, org);
        }

        return createNewOrder(org, request);
    }

    private Organization validateTenant(UUID tenantId) {
        return organizationRepository.findById(tenantId)
                .orElseThrow(() -> new TenantNotFoundException(tenantId));
    }

    private void validateOrderData(OrderIngestionRequest request) {
        if (request.getExternalOrderId() == null || request.getExternalOrderId().trim().isEmpty()) {
            throw new BadRequestException("externalOrderId is required");
        }
        
        if (request.getStoreId() == null) {
            throw new BadRequestException("storeId is required");
        }

        if (request.getLineItems() != null && !request.getLineItems().isEmpty()) {
            for (OrderIngestionRequest.LineItemRequest item : request.getLineItems()) {
                if (item.getLineItemId() == null || item.getLineItemId().trim().isEmpty()) {
                    throw new BadRequestException("lineItemId is required for all line items");
                }
                if (item.getQuantity() == null || item.getQuantity() <= 0) {
                    throw new BadRequestException("quantity must be positive for line item: " + item.getLineItemId());
                }
                if (item.getUnitPrice() == null || item.getUnitPrice().compareTo(BigDecimal.ZERO) < 0) {
                    throw new BadRequestException("unitPrice must be non-negative for line item: " + item.getLineItemId());
                }
            }
        }
    }

    private List<OrderItem> createOrderItems(Organization org, Order order, List<OrderIngestionRequest.LineItemRequest> lineItems) {
        if (lineItems == null || lineItems.isEmpty()) {
            return new ArrayList<>();
        }
        
        return lineItems.stream()
                .map(line -> createOrderItem(org, order, line))
                .collect(Collectors.toList());
    }

    private OrderItem createOrderItem(Organization org, Order order, OrderIngestionRequest.LineItemRequest line) {
        OrderItem item = new OrderItem();
        item.setOrganization(org);
        item.setOrder(order);
        item.setLineItemId(line.getLineItemId());
        item.setSku(line.getSku());
        item.setProductTitle(line.getProductTitle());
        item.setQuantity(line.getQuantity());
        item.setUnitPrice(line.getUnitPrice());

        if (line.getTotalPrice() != null) {
            item.setTotalPrice(line.getTotalPrice());
        } else {
            
            BigDecimal total = line.getUnitPrice().multiply(BigDecimal.valueOf(line.getQuantity()));
            item.setTotalPrice(total);
        }
        
        return item;
    }

    private Order saveOrderWithItems(Order order, List<OrderItem> items) {
        order.setOrderItems(items);
        return orderRepository.save(order);
    }

    private OrderResponse updateExistingOrder(Order existingOrder, OrderIngestionRequest request, Organization org) {
        
        if (request.getExternalOrderNumber() != null) {
            existingOrder.setExternalOrderNumber(request.getExternalOrderNumber());
        }
        if (request.getStatus() != null) {
            existingOrder.setStatus(parseOrderStatus(request.getStatus()));
        }
        if (request.getFinancialStatus() != null) {
            existingOrder.setFinancialStatus(parseFinancialStatus(request.getFinancialStatus()));
        }
        if (request.getFulfillmentStatus() != null) {
            existingOrder.setFulfillmentStatus(parseFulfillmentStatus(request.getFulfillmentStatus()));
        }
        if (request.getCustomerEmail() != null) {
            existingOrder.setCustomerEmail(request.getCustomerEmail());
        }
        if (request.getOrderTotal() != null) {
            existingOrder.setOrderTotal(request.getOrderTotal());
        }
        if (request.getCurrency() != null) {
            existingOrder.setCurrency(request.getCurrency());
        }
        if (request.getOrderCreatedAt() != null) {
            existingOrder.setOrderCreatedAt(request.getOrderCreatedAt());
        }
        if (request.getOrderUpdatedAt() != null) {
            existingOrder.setOrderUpdatedAt(request.getOrderUpdatedAt());
        }

        if (request.getLineItems() != null && !request.getLineItems().isEmpty()) {
            
            existingOrder.getOrderItems().clear();
            List<OrderItem> newItems = createOrderItems(org, existingOrder, request.getLineItems());
            existingOrder.setOrderItems(newItems);
        }
        
        Order saved = orderRepository.save(existingOrder);
        return orderService.toResponse(saved);
    }

    private OrderResponse createNewOrder(Organization org, OrderIngestionRequest request) {
        
        Website website = websiteRepository.findById(request.getStoreId())
                .orElseThrow(() -> new ResourceNotFoundException("Website/Store not found: " + request.getStoreId()));
        
        if (!website.getOrgId().equals(org.getId())) {
            throw new BadRequestException("Website does not belong to the specified organization");
        }

        Order order = new Order();
        order.setOrganization(org);
        order.setWebsite(website);
        order.setExternalOrderId(request.getExternalOrderId());
        order.setExternalOrderNumber(request.getExternalOrderNumber());
        order.setStatus(parseOrderStatus(request.getStatus()));
        order.setFinancialStatus(parseFinancialStatus(request.getFinancialStatus()));
        order.setFulfillmentStatus(parseFulfillmentStatus(request.getFulfillmentStatus()));
        order.setCustomerEmail(request.getCustomerEmail());
        order.setOrderTotal(request.getOrderTotal() != null ? request.getOrderTotal() : BigDecimal.ZERO);
        order.setCurrency(request.getCurrency());
        order.setOrderCreatedAt(request.getOrderCreatedAt());
        order.setOrderUpdatedAt(request.getOrderUpdatedAt());

        List<OrderItem> items = createOrderItems(org, order, request.getLineItems());

        Order saved = saveOrderWithItems(order, items);
        
        return orderService.toResponse(saved);
    }

    private OrderStatus parseOrderStatus(String status) {
        if (status == null) return OrderStatus.CREATED;
        try {
            return OrderStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException e) {
            return OrderStatus.CREATED;
        }
    }
    
    private FinancialStatus parseFinancialStatus(String status) {
        if (status == null) return FinancialStatus.UNKNOWN;
        try {
            return FinancialStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException e) {
            return FinancialStatus.UNKNOWN;
        }
    }
    
    private FulfillmentOverallStatus parseFulfillmentStatus(String status) {
        if (status == null) return FulfillmentOverallStatus.UNKNOWN;
        try {
            return FulfillmentOverallStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException e) {
            return FulfillmentOverallStatus.UNKNOWN;
        }
    }
}

