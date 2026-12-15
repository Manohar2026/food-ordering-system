package com.restaurant.ordering.dto;

import jakarta.validation.constraints.Positive;

public class UpdateQuantityRequest {

    @Positive(message = "Quantity must be greater than zero")
    private int quantity;

    public UpdateQuantityRequest() {
    }

    public UpdateQuantityRequest(int quantity) {
        this.quantity = quantity;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

}
