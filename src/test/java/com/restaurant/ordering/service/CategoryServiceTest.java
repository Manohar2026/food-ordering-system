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

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private CategoryService categoryService;

    @Test
    void createCategory_savesAndReturnsIt() {
        when(categoryRepository.save(any(Category.class))).thenAnswer(inv -> {
            Category c = inv.getArgument(0);
            c.setId(1L);
            return c;
        });

        CategoryResponse response = categoryService.createCategory(new CategoryRequest("Beverages"));

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.name()).isEqualTo("Beverages");
    }

    @Test
    void updateCategory_notFound_throws404() {
        when(categoryRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> categoryService.updateCategory(99L, new CategoryRequest("New Name")))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("404");
    }

    @Test
    void updateCategory_success_changesName() {
        Category existing = new Category("Old Name");
        existing.setId(1L);
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(categoryRepository.save(any(Category.class))).thenAnswer(inv -> inv.getArgument(0));

        CategoryResponse response = categoryService.updateCategory(1L, new CategoryRequest("New Name"));

        assertThat(response.name()).isEqualTo("New Name");
    }

    @Test
    void getAllCategories_returnsAll() {
        Category a = new Category("A");
        a.setId(1L);
        Category b = new Category("B");
        b.setId(2L);
        when(categoryRepository.findAll()).thenReturn(List.of(a, b));

        List<CategoryResponse> result = categoryService.getAllCategories();

        assertThat(result).hasSize(2);
    }
}
