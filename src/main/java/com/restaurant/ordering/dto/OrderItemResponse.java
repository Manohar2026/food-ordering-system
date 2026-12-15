package com.restaurant.ordering.dto;

import java.math.BigDecimal;

public class OrderItemResponse {

    private String productName;

    private BigDecimal unitPrice;

    private int quantity;

    private BigDecimal subtotal;

    public OrderItemResponse() {
    }

    public OrderItemResponse(String productName, BigDecimal unitPrice, int quantity, BigDecimal subtotal) {
        this.productName = productName;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
        this.subtotal = subtotal;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }

}
