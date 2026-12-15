package com.restaurant.ordering.service;

import com.restaurant.ordering.dto.CategoryRequest;
import com.restaurant.ordering.dto.CategoryResponse;
import com.restaurant.ordering.entity.Category;
import com.restaurant.ordering.repository.CategoryRepository;
import com.restaurant.ordering.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private CategoryService categoryService;

    @Test
    void createCategory_savesCategoryAndReturnsCreatedCategory() {
        when(categoryRepository.save(any(Category.class))).thenAnswer(invocation -> {
            Category category = invocation.getArgument(0);
            category.setId(12L);
            return category;
        });

        CategoryResponse response = categoryService.createCategory(new CategoryRequest("Beverages"));

        assertThat(response.getId()).isEqualTo(12L);
        assertThat(response.getName()).isEqualTo("Beverages");
        verify(categoryRepository).save(any(Category.class));
    }

    @Test
    void updateCategory_updatesExistingCategory() {
        Category existing = new Category("Old name");
        existing.setId(12L);
        when(categoryRepository.findById(12L)).thenReturn(Optional.of(existing));
        when(categoryRepository.save(existing)).thenReturn(existing);

        CategoryResponse response = categoryService.updateCategory(12L, new CategoryRequest("Beverages"));

        assertThat(response.getId()).isEqualTo(12L);
        assertThat(response.getName()).isEqualTo("Beverages");
        verify(categoryRepository).save(existing);
    }

    @Test
    void updateCategory_missingCategory_throwsNotFound() {
        when(categoryRepository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> categoryService.updateCategory(404L, new CategoryRequest("Beverages")))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("404");
    }

    @Test
    void deleteCategory_withoutProducts_deletesCategory() {
        Category category = new Category("Empty category");
        category.setId(12L);
        when(categoryRepository.findById(12L)).thenReturn(Optional.of(category));
        when(productRepository.findByCategoryId(12L)).thenReturn(java.util.List.of());

        categoryService.deleteCategory(12L);

        verify(categoryRepository).delete(category);
    }

    @Test
    void deleteCategory_withProducts_rejectsDeletion() {
        Category category = new Category("Beverages");
        category.setId(12L);
        when(categoryRepository.findById(12L)).thenReturn(Optional.of(category));
        when(productRepository.findByCategoryId(12L))
                .thenReturn(java.util.List.of(org.mockito.Mockito.mock(com.restaurant.ordering.entity.Product.class)));

        assertThatThrownBy(() -> categoryService.deleteCategory(12L))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("still contains products");

        org.mockito.Mockito.verify(categoryRepository, org.mockito.Mockito.never()).delete(category);
    }

    @Test
    void deleteCategory_missingCategory_throwsNotFound() {
        when(categoryRepository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> categoryService.deleteCategory(404L))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("404");
    }
}
