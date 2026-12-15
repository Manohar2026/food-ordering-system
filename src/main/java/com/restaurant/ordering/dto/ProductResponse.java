package com.restaurant.ordering.dto;

import java.math.BigDecimal;

public class ProductResponse {

    private Long id;

    private String name;

    private BigDecimal price;

    private boolean available;

    private Long categoryId;

    private String categoryName;

    private String imageUrl;

    public ProductResponse() {
    }

    public ProductResponse(Long id, String name, BigDecimal price, boolean available, Long categoryId, String categoryName, String imageUrl) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.available = available;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.imageUrl = imageUrl;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

}
