package com.restaurant.ordering.dto;

import jakarta.validation.constraints.NotNull;

public record AvailabilityRequest(
        @NotNull(message = "Available flag is required") Boolean available
) {
}
