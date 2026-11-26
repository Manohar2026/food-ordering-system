package com.restaurant.ordering.dto;

import com.restaurant.ordering.entity.OrderStatus;
import jakarta.validation.constraints.NotNull;

public record OrderStatusUpdateRequest(
        @NotNull(message = "Status is required") OrderStatus status
) {
}
