package com.example.coursework_danilov_v.controller;

import com.example.coursework_danilov_v.dto.category.CategoryRequest;
import com.example.coursework_danilov_v.dto.category.CategoryResponse;
import com.example.coursework_danilov_v.dto.product.ProductResponse;
import com.example.coursework_danilov_v.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/categories")
@RequiredArgsConstructor
@SecurityRequirement(name = "oauth2")
@PreAuthorize("hasRole('MANAGER')")
@Tag(name = "Categories", description = "API для управління категоріями продуктів")
public class CategoryController {
    private final CategoryService categoryService;

    @Operation(
            summary = "Створити категорію",
            description = "Додає нову категорію у систему"
    )
    @PostMapping
    public CategoryResponse create(@RequestBody CategoryRequest request) {
        return categoryService.createCategory(request);
    }

    @Operation(
            summary = "Отримати категорію за ID",
            description = "Повертає категорію за її унікальним ідентифікатором"
    )
    @GetMapping("/{id}")
    public CategoryResponse getById(@PathVariable Long id) {
        return categoryService.getById(id);
    }

    @Operation(
            summary = "Отримати всі категорії",
            description = "Повертає список всіх категорій"
    )
    @GetMapping
    public List<CategoryResponse> getAll() {
        return categoryService.getAll();
    }

    @Operation(
            summary = "Оновити категорію",
            description = "Оновлює дані категорії за ID"
    )
    @PutMapping("/{id}")
    public CategoryResponse update(@PathVariable Long id,
                                   @RequestBody CategoryRequest request) {
        return categoryService.updateCategory(id, request);
    }

    @Operation(
            summary = "Видалити категорію",
            description = "Видаляє категорію із системи"
    )
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        categoryService.deleteCategory(id);
    }

    @Operation(
            summary = "Отримати всі продукти в категорії",
            description = "Повертає список всіх продуктів в категорії за ID"
    )
    @GetMapping("/{id}/products")
    public List<ProductResponse> getProducts(@PathVariable Long id) {
        return categoryService.getCategoryProducts(id);
    }
}
