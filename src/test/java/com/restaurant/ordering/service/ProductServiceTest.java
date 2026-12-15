package com.restaurant.ordering.service;

import com.restaurant.ordering.dto.ProductRequest;
import com.restaurant.ordering.dto.ProductResponse;
import com.restaurant.ordering.entity.Category;
import com.restaurant.ordering.entity.Product;
import com.restaurant.ordering.repository.CategoryRepository;
import com.restaurant.ordering.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private ProductService productService;

    private Category category() {
        Category c = new Category("Beverages");
        c.setId(1L);
        return c;
    }

    @Test
    void createProduct_success() {
        Category category = category();
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(productRepository.save(any(Product.class))).thenAnswer(inv -> {
            Product p = inv.getArgument(0);
            p.setId(10L);
            return p;
        });

        ProductResponse response = productService.createProduct(
                new ProductRequest("Cold Coffee", new BigDecimal("120.00"), 1L, null));

        assertThat(response.getId()).isEqualTo(10L);
        assertThat(response.getName()).isEqualTo("Cold Coffee");
        assertThat(response.isAvailable()).isTrue();
        assertThat(response.getCategoryId()).isEqualTo(1L);
    }

    @Test
    void createProduct_categoryNotFound_throws404() {
        when(categoryRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.createProduct(
                new ProductRequest("Cold Coffee", new BigDecimal("120.00"), 99L, null)))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("404");
    }

    @Test
    void setAvailability_marksProductUnavailable() {
        Product product = new Product("Cold Coffee", new BigDecimal("120.00"), category());
        product.setId(10L);
        when(productRepository.findById(10L)).thenReturn(Optional.of(product));
        when(productRepository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        ProductResponse response = productService.setAvailability(10L, false);

        assertThat(response.isAvailable()).isFalse();
    }

    @Test
    void removeProduct_deletesIt() {
        Product product = new Product("Cold Coffee", new BigDecimal("120.00"), category());
        product.setId(10L);
        when(productRepository.findById(10L)).thenReturn(Optional.of(product));

        productService.removeProduct(10L);

        verify(productRepository).delete(product);
    }

    @Test
    void removeProduct_notFound_throws404() {
        when(productRepository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.removeProduct(404L))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("404");
    }
}
