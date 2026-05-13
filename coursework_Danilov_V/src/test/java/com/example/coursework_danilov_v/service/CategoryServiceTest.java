package com.example.coursework_danilov_v.service;

import com.example.coursework_danilov_v.dto.category.CategoryRequest;
import com.example.coursework_danilov_v.dto.category.CategoryResponse;
import com.example.coursework_danilov_v.dto.product.ProductResponse;
import com.example.coursework_danilov_v.model.Category;
import com.example.coursework_danilov_v.model.Product;
import com.example.coursework_danilov_v.repository.CategoryRepository;
import com.example.coursework_danilov_v.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;


import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class CategoryServiceTest {
    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private CategoryService categoryService;

    @Test
    void createCategory_success() {

        CategoryRequest request = new CategoryRequest();
        request.setName("Tech");

        when(categoryRepository.findByName("Tech"))
                .thenReturn(Optional.empty());

        when(categoryRepository.save(any(Category.class)))
                .thenReturn(new Category());

        CategoryResponse response = categoryService.createCategory(request);

        assertNotNull(response);
        verify(categoryRepository).save(any(Category.class));
    }

    @Test
    void createCategory_shouldThrow_whenExists() {

        CategoryRequest request = new CategoryRequest();
        request.setName("Tech");

        when(categoryRepository.findByName("Tech"))
                .thenReturn(Optional.of(new Category()));

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> categoryService.createCategory(request));

        assertEquals("Category with this name already exists", ex.getMessage());
    }

    @Test
    void getById_success() {

        Category category = new Category();
        category.setId(1L);

        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(category));

        CategoryResponse response = categoryService.getById(1L);

        assertNotNull(response);
    }

    @Test
    void getById_shouldThrow_whenNotFound() {

        when(categoryRepository.findById(1L))
                .thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> categoryService.getById(1L));

        assertEquals("Category not found", ex.getMessage());
    }

    @Test
    void getAll_success() {

        when(categoryRepository.findAll())
                .thenReturn(List.of(new Category(), new Category()));

        List<CategoryResponse> result = categoryService.getAll();

        assertEquals(2, result.size());
    }

    @Test
    void updateCategory_success() {

        Long id = 1L;

        Category category = new Category();
        category.setId(id);

        CategoryRequest request = new CategoryRequest();
        request.setName("New");

        when(categoryRepository.findById(id))
                .thenReturn(Optional.of(category));

        when(categoryRepository.findByName("New"))
                .thenReturn(Optional.empty());

        when(categoryRepository.save(any(Category.class)))
                .thenReturn(category);

        CategoryResponse response = categoryService.updateCategory(id, request);

        assertEquals("New", category.getName());
        verify(categoryRepository).save(category);
    }

    @Test
    void updateCategory_shouldThrow_whenNotFound() {

        when(categoryRepository.findById(1L))
                .thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> categoryService.updateCategory(1L, new CategoryRequest()));

        assertEquals("Category not found", ex.getMessage());
    }

    @Test
    void updateCategory_shouldThrow_whenNameExists() {

        Long id = 1L;

        Category existing = new Category();
        existing.setId(id);

        Category another = new Category();
        another.setId(2L);

        CategoryRequest request = new CategoryRequest();
        request.setName("Tech");

        when(categoryRepository.findById(id))
                .thenReturn(Optional.of(existing));

        when(categoryRepository.findByName("Tech"))
                .thenReturn(Optional.of(another));

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> categoryService.updateCategory(id, request));

        assertEquals("Category with this name already exists", ex.getMessage());
    }

    @Test
    void deleteCategory_shouldThrow_whenNotFound() {

        when(categoryRepository.existsById(1L)).thenReturn(false);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> categoryService.deleteCategory(1L));

        assertEquals("Category not found", ex.getMessage());
    }

    @Test
    void deleteCategory_shouldThrow_whenHasProducts() {

        when(categoryRepository.existsById(1L)).thenReturn(true);

        when(productRepository.findByCategoryId(1L))
                .thenReturn(Optional.of(new Product()));

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> categoryService.deleteCategory(1L));

        assertEquals("Cannot delete category with products", ex.getMessage());
    }

    @Test
    void deleteCategory_success() {

        when(categoryRepository.existsById(1L)).thenReturn(true);

        when(productRepository.findByCategoryId(1L))
                .thenReturn(Optional.empty());

        categoryService.deleteCategory(1L);

        verify(categoryRepository).deleteById(1L);
    }

    @Test
    void getCategoryProducts_success() {

        Product product = new Product();
        product.setName("Laptop");

        Category category = new Category();
        category.setProducts(List.of(product));

        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(category));

        List<ProductResponse> result = categoryService.getCategoryProducts(1L);

        assertEquals(1, result.size());
    }

    @Test
    void getCategoryProducts_shouldThrow_whenNotFound() {

        when(categoryRepository.findById(1L))
                .thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> categoryService.getCategoryProducts(1L));

        assertEquals("Category not found", ex.getMessage());
    }
}
