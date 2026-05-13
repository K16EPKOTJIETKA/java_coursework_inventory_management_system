package com.example.coursework_danilov_v.controller;

import com.example.coursework_danilov_v.dto.product.ProductRequest;
import com.example.coursework_danilov_v.dto.product.ProductResponse;
import com.example.coursework_danilov_v.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
@SecurityRequirement(name = "oauth2")
@PreAuthorize("hasRole('MANAGER')")
@Tag(name = "Products", description = "API для управління продуктами")
public class ProductController {
    private final ProductService productService;

    @Operation(
            summary = "Створити продукт",
            description = "Додає новий продукт у систему"
    )
    @PostMapping
    public ProductResponse create(@Valid @RequestBody ProductRequest request) {
        return productService.createProduct(request);
    }

    @Operation(
            summary = "Отримати продукт за ID",
            description = "Повертає продукт за його унікальним ідентифікатором"
    )
    @GetMapping("/{id}")
    public ProductResponse getById(@PathVariable Long id) {
        return productService.getById(id);
    }

    @Operation(
            summary = "Отримати всі продукти",
            description = "Повертає список всіх продуктів"
    )
    @GetMapping
    public List<ProductResponse> getAll() {
        return productService.getAll();
    }

    @Operation(
            summary = "Оновити продукт",
            description = "Оновлює дані продукту за ID"
    )
    @PutMapping("/{id}")
    public ProductResponse update(@PathVariable Long id,@Valid @RequestBody ProductRequest request
    ) {
        return productService.updateProduct(id, request);
    }

    @Operation(
            summary = "Видалити продукт",
            description = "Видаляє продукт із системи"
    )
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        productService.deleteProduct(id);
    }
}
