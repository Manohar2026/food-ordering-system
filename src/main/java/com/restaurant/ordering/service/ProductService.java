package com.restaurant.ordering.service;

import com.restaurant.ordering.dto.ProductRequest;
import com.restaurant.ordering.dto.ProductResponse;
import com.restaurant.ordering.entity.Category;
import com.restaurant.ordering.entity.Product;
import com.restaurant.ordering.repository.CategoryRepository;
import com.restaurant.ordering.repository.ProductRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public ProductService(ProductRepository productRepository, CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    @Transactional
    public ProductResponse createProduct(ProductRequest request) {
        Category category = findCategory(request.getCategoryId());
        Product product = new Product(request.getName(), request.getPrice(), category);
        product.setImageUrl(request.getImageUrl());
        productRepository.save(product);
        return toResponse(product);
    }

    @Transactional
    public ProductResponse updateProduct(Long id, ProductRequest request) {
        Product product = findProduct(id);
        Category category = findCategory(request.getCategoryId());
        product.setName(request.getName());
        product.setPrice(request.getPrice());
        product.setCategory(category);
        product.setImageUrl(request.getImageUrl());
        productRepository.save(product);
        return toResponse(product);
    }

    @Transactional
    public void removeProduct(Long id) {
        Product product = findProduct(id);
        productRepository.delete(product);
    }

    @Transactional
    public ProductResponse setAvailability(Long id, boolean available) {
        Product product = findProduct(id);
        product.setAvailable(available);
        productRepository.save(product);
        return toResponse(product);
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> getAllProducts(Long categoryId) {
        List<Product> products = (categoryId != null)
                ? productRepository.findByCategoryId(categoryId)
                : productRepository.findAll();
        return products.stream().map(this::toResponse).toList();
    }

    private Product findProduct(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found: " + id));
    }

    private Category findCategory(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Category not found: " + id));
    }

    private ProductResponse toResponse(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getPrice(),
                product.isAvailable(),
                product.getCategory().getId(),
                product.getCategory().getName(),
                product.getImageUrl()
        );
    }
}
