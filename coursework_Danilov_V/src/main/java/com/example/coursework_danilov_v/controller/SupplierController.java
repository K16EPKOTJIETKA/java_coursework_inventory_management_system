package com.example.coursework_danilov_v.controller;


import com.example.coursework_danilov_v.dto.product.ProductResponse;
import com.example.coursework_danilov_v.dto.supplier.SupplierRequest;
import com.example.coursework_danilov_v.dto.supplier.SupplierResponse;
import com.example.coursework_danilov_v.service.SupplierService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/suppliers")
@RequiredArgsConstructor
@SecurityRequirement(name = "oauth2")
@PreAuthorize("hasRole('MANAGER')")
@Tag(name = "Suppliers", description = "API для управління постачальниками")
public class SupplierController {
    private final SupplierService supplierService;

    @Operation(summary = "Створити постачальника", description = "Додає нового постачальника")
    @PostMapping
    public SupplierResponse create(@Valid @RequestBody SupplierRequest request) {
        return supplierService.createSupplier(request);
    }

    @Operation(summary = "Отримати постачальника за ID")
    @GetMapping("/{id}")
    public SupplierResponse getById(@PathVariable Long id) {
        return supplierService.getById(id);
    }

    @Operation(summary = "Отримати всіх постачальників")
    @GetMapping
    public List<SupplierResponse> getAll() {
        return supplierService.getAll();
    }

    @Operation(summary = "Оновити постачальника")
    @PutMapping("/{id}")
    public SupplierResponse update(@PathVariable Long id, @Valid @RequestBody SupplierRequest request) {
        return supplierService.updateSupplier(id, request);
    }

    @Operation(summary = "Видалити постачальника")
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        supplierService.deleteSupplier(id);
    }

    @Operation(
            summary = "Додати продукт постачальнику",
            description = "Прив’язує продукт до постачальника"
    )
    @PostMapping("/{supplierId}/products/{productId}")
    public void addProduct(
            @PathVariable Long supplierId,
            @PathVariable Long productId
    ) {
        supplierService.addProductToSupplier(supplierId, productId);
    }

    @Operation(
            summary = "Отримати продукти постачальника",
            description = "Повертає список продуктів, які належать постачальнику"
    )
    @GetMapping("/{supplierId}/products")
    public List<ProductResponse> getProducts(@PathVariable Long supplierId) {
        return supplierService.getSupplierProducts(supplierId);
    }
}
