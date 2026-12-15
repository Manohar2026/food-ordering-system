package com.restaurant.ordering.controller;

import com.restaurant.ordering.dto.AvailabilityRequest;
import com.restaurant.ordering.dto.ProductRequest;
import com.restaurant.ordering.dto.ProductResponse;
import com.restaurant.ordering.service.ProductService;
import org.springframework.http.HttpStatus;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductResponse create(@Valid @RequestBody ProductRequest request) {
        return productService.createProduct(request);
    }

    @PutMapping("/{id}")
    public ProductResponse update(@PathVariable Long id, @Valid @RequestBody ProductRequest request) {
        return productService.updateProduct(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(@PathVariable Long id) {
        productService.removeProduct(id);
    }

    @PatchMapping("/{id}/availability")
    public ProductResponse setAvailability(@PathVariable Long id, @Valid @RequestBody AvailabilityRequest request) {
        return productService.setAvailability(id, request.getAvailable());
    }

    // Menu retrieval. Optional categoryId filters by category;
    // returns all products (available and unavailable) - staff need to see both.
    @GetMapping
    public List<ProductResponse> getAll(@RequestParam(required = false) Long categoryId) {
        return productService.getAllProducts(categoryId);
    }
}
