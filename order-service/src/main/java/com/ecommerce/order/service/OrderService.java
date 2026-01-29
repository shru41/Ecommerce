package com.ecommerce.order.service;

import com.ecommerce.order.client.CartServiceClient;
import com.ecommerce.order.client.InventoryServiceClient;
import com.ecommerce.order.dto.*;
import com.ecommerce.order.entity.Order;
import com.ecommerce.order.entity.OrderItem;
import com.ecommerce.order.exception.OrderProcessingException;
import com.ecommerce.order.exception.ResourceNotFoundException;
import com.ecommerce.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {
    private final OrderRepository orderRepository;
    private final CartServiceClient cartServiceClient;
    private final InventoryServiceClient inventoryServiceClient;

    @Transactional
    public OrderDTO createOrder(CreateOrderRequest request) {
        // Get cart from cart service
        CartDTO cart = cartServiceClient.getCart(request.getUserId());
        if (cart == null || cart.getItems() == null || cart.getItems().isEmpty()) {
            throw new OrderProcessingException("Cart is empty. Cannot create order.");
        }

        // Validate inventory before processing
        validateInventory(cart);

        // Create order
        Order order = new Order();
        order.setUserId(request.getUserId());
        order.setAddressId(request.getAddressId());
        order.setStatus(Order.OrderStatus.PENDING);
        order.setPaymentMethod(request.getPaymentMethod());
        order.setPaymentStatus("PENDING");
        order.setCreatedAt(LocalDateTime.now());

        // Create order items
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (CartItemDTO cartItem : cart.getItems()) {
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProductId(cartItem.getProductId());
            orderItem.setProductName(cartItem.getProductName());
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setPrice(cartItem.getPrice());
            orderItem.setSubtotal(cartItem.getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity())));
            order.getItems().add(orderItem);
            totalAmount = totalAmount.add(orderItem.getSubtotal());
        }

        order.setTotalAmount(totalAmount);

        // Process payment (simulated)
        boolean paymentSuccess = processPayment(order);
        if (!paymentSuccess) {
            throw new OrderProcessingException("Payment processing failed");
        }

        // Reduce inventory
        try {
            for (CartItemDTO cartItem : cart.getItems()) {
                inventoryServiceClient.reduceInventory(cartItem.getProductId(), cartItem.getQuantity());
            }
        } catch (Exception e) {
            log.error("Failed to reduce inventory", e);
            throw new OrderProcessingException("Failed to update inventory: " + e.getMessage());
        }

        // Update order status
        order.setStatus(Order.OrderStatus.CONFIRMED);
        order.setPaymentStatus("COMPLETED");
        order.setUpdatedAt(LocalDateTime.now());

        Order savedOrder = orderRepository.save(order);
        return mapToDTO(savedOrder);
    }

    public OrderDTO getOrderById(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));
        return mapToDTO(order);
    }

    public List<OrderDTO> getOrdersByUserId(Long userId) {
        return orderRepository.findByUserId(userId).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public List<OrderDTO> getAllOrders() {
        return orderRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public List<OrderDTO> getOrdersByStatus(String status) {
        Order.OrderStatus orderStatus = Order.OrderStatus.valueOf(status.toUpperCase());
        return orderRepository.findByStatus(orderStatus).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public OrderDTO updateOrderStatus(Long orderId, String status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));

        Order.OrderStatus newStatus = Order.OrderStatus.valueOf(status.toUpperCase());
        order.setStatus(newStatus);
        order.setUpdatedAt(LocalDateTime.now());

        return mapToDTO(orderRepository.save(order));
    }

    @Transactional
    public OrderDTO cancelOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));

        if (order.getStatus() == Order.OrderStatus.DELIVERED || order.getStatus() == Order.OrderStatus.CANCELLED) {
            throw new OrderProcessingException("Cannot cancel order with status: " + order.getStatus());
        }

        // Restore inventory
        try {
            for (OrderItem item : order.getItems()) {
                // Note: In a real system, you'd need an endpoint to increase inventory
                // For now, we'll just mark the order as cancelled
            }
        } catch (Exception e) {
            log.error("Failed to restore inventory", e);
        }

        order.setStatus(Order.OrderStatus.CANCELLED);
        order.setUpdatedAt(LocalDateTime.now());

        return mapToDTO(orderRepository.save(order));
    }

    private void validateInventory(CartDTO cart) {
        // This validation should ideally be done through cart service's validate endpoint
        // For simplicity, we'll assume cart service validates before checkout
        if (cart.getItems().isEmpty()) {
            throw new OrderProcessingException("Cart is empty");
        }
    }

    private boolean processPayment(Order order) {
        // Simulate payment processing
        // In a real system, this would integrate with a payment gateway
        log.info("Processing payment for order: {}", order.getId());
        try {
            Thread.sleep(100); // Simulate payment processing time
            return true; // Simulate successful payment
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    private OrderDTO mapToDTO(Order order) {
        OrderDTO dto = new OrderDTO();
        dto.setId(order.getId());
        dto.setUserId(order.getUserId());
        dto.setAddressId(order.getAddressId());
        dto.setStatus(order.getStatus().name());
        dto.setTotalAmount(order.getTotalAmount());
        dto.setCreatedAt(order.getCreatedAt());
        dto.setUpdatedAt(order.getUpdatedAt());
        dto.setPaymentMethod(order.getPaymentMethod());
        dto.setPaymentStatus(order.getPaymentStatus());

        List<OrderItemDTO> itemDTOs = order.getItems().stream()
                .map(item -> {
                    OrderItemDTO itemDTO = new OrderItemDTO();
                    itemDTO.setId(item.getId());
                    itemDTO.setProductId(item.getProductId());
                    itemDTO.setProductName(item.getProductName());
                    itemDTO.setQuantity(item.getQuantity());
                    itemDTO.setPrice(item.getPrice());
                    itemDTO.setSubtotal(item.getSubtotal());
                    return itemDTO;
                })
                .collect(Collectors.toList());

        dto.setItems(itemDTOs);
        return dto;
    }
}
