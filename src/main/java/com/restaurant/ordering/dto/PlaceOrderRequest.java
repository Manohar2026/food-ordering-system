package com.restaurant.ordering.dto;

import jakarta.validation.constraints.NotBlank;

public record PlaceOrderRequest(
        @NotBlank(message = "Customer mobile number is required") String customerMobileNumber
) {
}
