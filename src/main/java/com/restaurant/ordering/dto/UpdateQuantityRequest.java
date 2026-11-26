package com.restaurant.ordering.dto;

import jakarta.validation.constraints.Positive;

public record UpdateQuantityRequest(
        @Positive(message = "Quantity must be greater than zero") int quantity
) {
}
