package com.restaurant.ordering.controller;

import com.restaurant.ordering.dto.OrderResponse;
import com.restaurant.ordering.dto.OrderStatusUpdateRequest;
import com.restaurant.ordering.dto.PlaceOrderRequest;
import com.restaurant.ordering.service.OrderService;
import org.springframework.http.HttpStatus;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/api/carts/{cartId}/place-order")
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse placeOrder(@PathVariable Long cartId, @Valid @RequestBody PlaceOrderRequest request) {
        return orderService.placeOrder(cartId, request.getCustomerMobileNumber());
    }

    // Restaurant staff order management.
    @GetMapping("/api/orders")
    public List<OrderResponse> getAllOrders() {
        return orderService.getAllOrders();
    }

    @GetMapping("/api/orders/{orderId}")
    public OrderResponse getOrder(@PathVariable Long orderId) {
        return orderService.getOrderById(orderId);
    }

    @PatchMapping("/api/orders/{orderId}/status")
    public OrderResponse updateStatus(@PathVariable Long orderId, @Valid @RequestBody OrderStatusUpdateRequest request) {
        return orderService.updateStatus(orderId, request.getStatus());
    }
}
