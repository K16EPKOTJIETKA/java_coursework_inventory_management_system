package com.example.coursework_danilov_v.service;

import com.example.coursework_danilov_v.dto.product.ProductRequest;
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

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private ProductService productService;

    @Test
    void createProduct_success() {

        ProductRequest request = new ProductRequest();
        request.setName("Laptop");
        request.setPrice(BigDecimal.valueOf(1000));
        request.setQuantity(5);
        request.setCategoryId(1L);

        Category category = new Category();
        category.setId(1L);

        Product product = new Product();
        product.setId(1L);
        product.setName("Laptop");
        product.setCategory(category);

        when(productRepository.findByName("Laptop"))
                .thenReturn(Optional.empty());

        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(category));

        when(productRepository.save(any(Product.class)))
                .thenReturn(product);

        ProductResponse response = productService.createProduct(request);

        assertNotNull(response);
        assertEquals("Laptop", response.getName());

        verify(productRepository).save(any(Product.class));
    }

    @Test
    void createProduct_shouldThrow_whenNameExists() {

        ProductRequest request = new ProductRequest();
        request.setName("Laptop");

        when(productRepository.findByName("Laptop"))
                .thenReturn(Optional.of(new Product()));

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> productService.createProduct(request));

        assertEquals("Product with this name already exists", ex.getMessage());
    }

    @Test
    void createProduct_shouldThrow_whenCategoryNotFound() {

        ProductRequest request = new ProductRequest();
        request.setName("Laptop");
        request.setCategoryId(1L);

        when(productRepository.findByName("Laptop"))
                .thenReturn(Optional.empty());

        when(categoryRepository.findById(1L))
                .thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> productService.createProduct(request));

        assertEquals("Category not found", ex.getMessage());
    }

    @Test
    void createProduct_shouldThrow_whenPriceNegative() {

        ProductRequest request = new ProductRequest();
        request.setName("Laptop");
        request.setPrice(BigDecimal.valueOf(-10));
        request.setQuantity(5);
        request.setCategoryId(1L);

        when(productRepository.findByName("Laptop"))
                .thenReturn(Optional.empty());

        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(new Category()));

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> productService.createProduct(request));

        assertEquals("Price cannot be negative", ex.getMessage());
    }

    @Test
    void updateProduct_success() {

        Long productId = 1L;

        ProductRequest request = new ProductRequest();
        request.setName("Updated");
        request.setDescription("Desc");
        request.setPrice(BigDecimal.valueOf(500));
        request.setQuantity(10);
        request.setCategoryId(2L);

        Product existing = new Product();
        existing.setId(productId);
        existing.setName("Old");

        Category category = new Category();
        category.setId(2L);

        when(productRepository.findById(productId))
                .thenReturn(Optional.of(existing));

        when(categoryRepository.findById(2L))
                .thenReturn(Optional.of(category));

        when(productRepository.findByName("Updated"))
                .thenReturn(Optional.empty());

        when(productRepository.save(any(Product.class)))
                .thenReturn(existing);

        ProductResponse response = productService.updateProduct(productId, request);

        assertEquals("Updated", existing.getName());
        assertEquals(10, existing.getQuantity());

        verify(productRepository).save(existing);
    }

    @Test
    void updateProduct_shouldThrow_whenProductNotFound() {

        when(productRepository.findById(1L))
                .thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> productService.updateProduct(1L, new ProductRequest()));

        assertEquals("Product not found", ex.getMessage());
    }

    @Test
    void updateProduct_shouldThrow_whenNameExists() {

        Long productId = 1L;

        ProductRequest request = new ProductRequest();
        request.setName("Laptop");
        request.setCategoryId(1L);
        request.setPrice(BigDecimal.ONE);
        request.setQuantity(1);

        Product existing = new Product();
        existing.setId(productId);

        Product another = new Product();
        another.setId(2L); // інший продукт з таким же ім’ям

        when(productRepository.findById(productId))
                .thenReturn(Optional.of(existing));

        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(new Category()));

        when(productRepository.findByName("Laptop"))
                .thenReturn(Optional.of(another));

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> productService.updateProduct(productId, request));

        assertEquals("Product with this name already exists", ex.getMessage());
    }

    @Test
    void getAll_success() {

        Product p1 = new Product();
        p1.setName("A");

        Product p2 = new Product();
        p2.setName("B");

        when(productRepository.findAll())
                .thenReturn(List.of(p1, p2));

        List<ProductResponse> result = productService.getAll();

        assertEquals(2, result.size());
        assertEquals("A", result.get(0).getName());
    }

    @Test
    void getById_success() {

        Product product = new Product();
        product.setId(1L);
        product.setName("Laptop");

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        ProductResponse response = productService.getById(1L);

        assertEquals("Laptop", response.getName());
    }

    @Test
    void getById_shouldThrow_whenNotFound() {

        when(productRepository.findById(1L))
                .thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> productService.getById(1L));

        assertEquals("Product not found", ex.getMessage());
    }

    @Test
    void deleteProduct_success() {

        when(productRepository.existsById(1L)).thenReturn(true);

        productService.deleteProduct(1L);

        verify(productRepository).deleteById(1L);
    }

    @Test
    void deleteProduct_shouldThrow_whenNotFound() {

        when(productRepository.existsById(1L)).thenReturn(false);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> productService.deleteProduct(1L));

        assertEquals("Product not found", ex.getMessage());
    }
}
