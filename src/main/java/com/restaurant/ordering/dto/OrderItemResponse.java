package com.restaurant.ordering.dto;

import java.math.BigDecimal;

public record OrderItemResponse(
        String productName,
        BigDecimal unitPrice,
        int quantity,
        BigDecimal subtotal
) {
}
