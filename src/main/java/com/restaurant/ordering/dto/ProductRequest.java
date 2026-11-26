package com.restaurant.ordering.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record ProductRequest(
        @NotBlank(message = "Product name is required") String name,
        @NotNull(message = "Price is required") @Positive(message = "Price must be greater than zero") BigDecimal price,
        @NotNull(message = "Category id is required") Long categoryId,
        String imageUrl
) {
}
