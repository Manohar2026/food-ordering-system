package com.restaurant.ordering.service;

import com.restaurant.ordering.dto.OrderItemResponse;
import com.restaurant.ordering.dto.OrderResponse;
import com.restaurant.ordering.entity.Cart;
import com.restaurant.ordering.entity.CartItem;
import com.restaurant.ordering.entity.Order;
import com.restaurant.ordering.entity.OrderItem;
import com.restaurant.ordering.entity.OrderStatus;
import com.restaurant.ordering.repository.CartRepository;
import com.restaurant.ordering.repository.OrderRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;

    public OrderService(OrderRepository orderRepository, CartRepository cartRepository) {
        this.orderRepository = orderRepository;
        this.cartRepository = cartRepository;
    }

    @Transactional
    public OrderResponse placeOrder(Long cartId, String customerMobileNumber) {
        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cart not found: " + cartId));

        if (cart.getItems().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cannot place an order from an empty cart");
        }

        // Re-validate products at order time - a product may have gone
        // unavailable after it was added to the cart.
        for (CartItem cartItem : cart.getItems()) {
            if (!cartItem.getProduct().isAvailable()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Product is no longer available: " + cartItem.getProduct().getName());
            }
        }

        Order order = new Order();
        order.setOrderNumber(generateOrderNumber());
        order.setCustomerMobileNumber(customerMobileNumber);
        order.setStatus(OrderStatus.PLACED);

        BigDecimal total = BigDecimal.ZERO;
        for (CartItem cartItem : cart.getItems()) {
            BigDecimal unitPrice = cartItem.getProduct().getPrice();
            BigDecimal subtotal = unitPrice.multiply(BigDecimal.valueOf(cartItem.getQuantity()));
            total = total.add(subtotal);

            OrderItem orderItem = new OrderItem(
                    order,
                    cartItem.getProduct().getName(),
                    unitPrice,
                    cartItem.getQuantity(),
                    subtotal
            );
            order.getItems().add(orderItem);
        }
        order.setTotalAmount(total);

        orderRepository.save(order);

        // Cart's job is done once it becomes an order.
        cartRepository.delete(cart);

        return toResponse(order);
    }

    @Transactional(readOnly = true)
    public java.util.List<OrderResponse> getAllOrders() {
        return orderRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long orderId) {
        return toResponse(findOrder(orderId));
    }

    @Transactional
    public OrderResponse updateStatus(Long orderId, OrderStatus newStatus) {
        Order order = findOrder(orderId);

        if (nextStatus(order.getStatus()) != newStatus) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Cannot move order from " + order.getStatus() + " to " + newStatus
                            + ". Expected next status: " + nextStatus(order.getStatus()));
        }

        order.setStatus(newStatus);
        orderRepository.save(order);
        return toResponse(order);
    }

    // Enforces the fixed lifecycle: PLACED -> PREPARING -> READY -> COMPLETED.
    // COMPLETED is terminal - no further transition allowed.
    private OrderStatus nextStatus(OrderStatus current) {
        return switch (current) {
            case PLACED -> OrderStatus.PREPARING;
            case PREPARING -> OrderStatus.READY;
            case READY -> OrderStatus.COMPLETED;
            case COMPLETED -> null;
        };
    }

    private Order findOrder(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found: " + orderId));
    }

    private String generateOrderNumber() {
        String candidate;
        do {
            candidate = "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        } while (orderRepository.findByOrderNumber(candidate).isPresent());
        return candidate;
    }

    private OrderResponse toResponse(Order order) {
        var items = order.getItems().stream()
                .map(i -> new OrderItemResponse(i.getProductName(), i.getUnitPrice(), i.getQuantity(), i.getSubtotal()))
                .toList();

        return new OrderResponse(
                order.getId(),
                order.getOrderNumber(),
                order.getCustomerMobileNumber(),
                items,
                order.getTotalAmount(),
                order.getStatus(),
                order.getCreatedAt()
        );
    }
}
