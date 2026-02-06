package com.example.FennixCommerceJavaAssignment.service;

import com.example.FennixCommerceJavaAssignment.dto.OrderItemCreateRequest;
import com.example.FennixCommerceJavaAssignment.dto.OrderItemResponse;
import com.example.FennixCommerceJavaAssignment.dto.OrderItemUpdateRequest;
import com.example.FennixCommerceJavaAssignment.exception.BadRequestException;
import com.example.FennixCommerceJavaAssignment.exception.ResourceNotFoundException;
import com.example.FennixCommerceJavaAssignment.model.entity.Order;
import com.example.FennixCommerceJavaAssignment.model.entity.OrderItem;
import com.example.FennixCommerceJavaAssignment.model.entity.Organization;
import com.example.FennixCommerceJavaAssignment.repository.OrderItemRepository;
import com.example.FennixCommerceJavaAssignment.repository.OrderRepository;
import com.example.FennixCommerceJavaAssignment.repository.OrganizationRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class OrderItemService {
    
    private final OrderItemRepository orderItemRepository;
    private final OrderRepository orderRepository;
    private final OrganizationRepository organizationRepository;
    
    public OrderItemService(OrderItemRepository orderItemRepository,
                           OrderRepository orderRepository,
                           OrganizationRepository organizationRepository) {
        this.orderItemRepository = orderItemRepository;
        this.orderRepository = orderRepository;
        this.organizationRepository = organizationRepository;
    }
    
    public OrderItemResponse createOrderItem(UUID orderId, OrderItemCreateRequest request) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));
        
        Organization organization = organizationRepository.findById(order.getOrgId())
                .orElseThrow(() -> new ResourceNotFoundException("Organization not found"));

        orderItemRepository.findByNaturalKey(order.getOrgId(), orderId, request.getLineItemId())
                .ifPresent(item -> {
                    throw new BadRequestException("Order item with lineItemId " + request.getLineItemId() + " already exists");
                });
        
        OrderItem orderItem = new OrderItem();
        orderItem.setOrganization(organization);
        orderItem.setOrder(order);
        orderItem.setLineItemId(request.getLineItemId());
        orderItem.setSku(request.getSku());
        orderItem.setProductTitle(request.getProductTitle());
        orderItem.setQuantity(request.getQuantity());
        orderItem.setUnitPrice(request.getUnitPrice());

        if (request.getTotalPrice() != null) {
            orderItem.setTotalPrice(request.getTotalPrice());
        } else {
            orderItem.setTotalPrice(request.getUnitPrice().multiply(BigDecimal.valueOf(request.getQuantity())));
        }
        
        OrderItem saved = orderItemRepository.save(orderItem);
        return mapToResponse(saved);
    }
    
    public OrderItemResponse getOrderItemById(UUID orderId, UUID orderItemId) {
        OrderItem orderItem = orderItemRepository.findById(orderItemId)
                .orElseThrow(() -> new ResourceNotFoundException("Order item not found with id: " + orderItemId));

        if (!orderItem.getOrderId().equals(orderId)) {
            throw new BadRequestException("Order item does not belong to the specified order");
        }
        
        return mapToResponse(orderItem);
    }
    
    public OrderItemResponse updateOrderItem(UUID orderId, UUID orderItemId, OrderItemUpdateRequest request) {
        OrderItem orderItem = orderItemRepository.findById(orderItemId)
                .orElseThrow(() -> new ResourceNotFoundException("Order item not found with id: " + orderItemId));

        if (!orderItem.getOrderId().equals(orderId)) {
            throw new BadRequestException("Order item does not belong to the specified order");
        }
        
        if (request.getLineItemId() != null) {
            orderItem.setLineItemId(request.getLineItemId());
        }
        if (request.getSku() != null) {
            orderItem.setSku(request.getSku());
        }
        if (request.getProductTitle() != null) {
            orderItem.setProductTitle(request.getProductTitle());
        }
        if (request.getQuantity() != null) {
            orderItem.setQuantity(request.getQuantity());
        }
        if (request.getUnitPrice() != null) {
            orderItem.setUnitPrice(request.getUnitPrice());
        }
        if (request.getTotalPrice() != null) {
            orderItem.setTotalPrice(request.getTotalPrice());
        } else if (request.getQuantity() != null || request.getUnitPrice() != null) {
            
            BigDecimal qty = BigDecimal.valueOf(orderItem.getQuantity());
            orderItem.setTotalPrice(orderItem.getUnitPrice().multiply(qty));
        }
        
        OrderItem saved = orderItemRepository.save(orderItem);
        return mapToResponse(saved);
    }
    
    public void deleteOrderItem(UUID orderId, UUID orderItemId) {
        OrderItem orderItem = orderItemRepository.findById(orderItemId)
                .orElseThrow(() -> new ResourceNotFoundException("Order item not found with id: " + orderItemId));

        if (!orderItem.getOrderId().equals(orderId)) {
            throw new BadRequestException("Order item does not belong to the specified order");
        }
        
        orderItemRepository.delete(orderItem);
    }
    
    public List<OrderItemResponse> getOrderItemsByOrderId(UUID orderId) {
        List<OrderItem> items = orderItemRepository.findByOrderId(orderId);
        return items.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    public Page<OrderItemResponse> getOrderItemsByOrderId(UUID orderId, Pageable pageable) {
        Page<OrderItem> items = orderItemRepository.findByOrderId(orderId, pageable);
        return items.map(this::mapToResponse);
    }
    
    private OrderItemResponse mapToResponse(OrderItem orderItem) {
        OrderItemResponse response = new OrderItemResponse();
        response.setId(orderItem.getId());
        response.setOrgId(orderItem.getOrgId());
        response.setOrderId(orderItem.getOrderId());
        response.setLineItemId(orderItem.getLineItemId());
        response.setSku(orderItem.getSku());
        response.setProductTitle(orderItem.getProductTitle());
        response.setQuantity(orderItem.getQuantity());
        response.setUnitPrice(orderItem.getUnitPrice());
        response.setTotalPrice(orderItem.getTotalPrice());
        response.setCreatedAt(orderItem.getCreatedAt());
        return response;
    }
}

