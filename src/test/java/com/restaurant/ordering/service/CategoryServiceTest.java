package com.restaurant.ordering.service;

import com.restaurant.ordering.dto.CategoryRequest;
import com.restaurant.ordering.dto.CategoryResponse;
import com.restaurant.ordering.entity.Category;
import com.restaurant.ordering.repository.CategoryRepository;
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

        assertThat(response.id()).isEqualTo(12L);
        assertThat(response.name()).isEqualTo("Beverages");
        verify(categoryRepository).save(any(Category.class));
    }

    @Test
    void updateCategory_updatesExistingCategory() {
        Category existing = new Category("Old name");
        existing.setId(12L);
        when(categoryRepository.findById(12L)).thenReturn(Optional.of(existing));
        when(categoryRepository.save(existing)).thenReturn(existing);

        CategoryResponse response = categoryService.updateCategory(12L, new CategoryRequest("Beverages"));

        assertThat(response.id()).isEqualTo(12L);
        assertThat(response.name()).isEqualTo("Beverages");
        verify(categoryRepository).save(existing);
    }

    @Test
    void updateCategory_missingCategory_throwsNotFound() {
        when(categoryRepository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> categoryService.updateCategory(404L, new CategoryRequest("Beverages")))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("404");
    }
}
