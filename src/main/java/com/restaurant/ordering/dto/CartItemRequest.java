package com.restaurant.ordering.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CartItemRequest(
        @NotNull(message = "Product id is required") Long productId,
        @Positive(message = "Quantity must be greater than zero") int quantity
) {
}
