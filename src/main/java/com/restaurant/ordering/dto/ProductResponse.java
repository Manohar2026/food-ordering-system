package com.restaurant.ordering.dto;

import java.math.BigDecimal;

public record ProductResponse(
        Long id,
        String name,
        BigDecimal price,
        boolean available,
        Long categoryId,
        String categoryName,
        String imageUrl
) {
}
