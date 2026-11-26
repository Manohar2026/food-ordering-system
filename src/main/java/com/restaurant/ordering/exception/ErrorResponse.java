package com.restaurant.ordering.exception;

public record ErrorResponse(int status, String error, String message) {
}
