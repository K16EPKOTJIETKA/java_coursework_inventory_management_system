package com.example.coursework_danilov_v.service;

import com.example.coursework_danilov_v.dto.product.ProductResponse;
import com.example.coursework_danilov_v.dto.supplier.SupplierRequest;
import com.example.coursework_danilov_v.dto.supplier.SupplierResponse;
import com.example.coursework_danilov_v.model.Product;
import com.example.coursework_danilov_v.model.Supplier;
import com.example.coursework_danilov_v.model.SupplierProduct;
import com.example.coursework_danilov_v.repository.ProductRepository;
import com.example.coursework_danilov_v.repository.SupplierProductRepository;
import com.example.coursework_danilov_v.repository.SupplierRepository;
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
public class SupplierServiceTest {
    @Mock
    private SupplierRepository supplierRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private SupplierProductRepository supplierProductRepository;

    @InjectMocks
    private SupplierService supplierService;

    @Test
    void createSupplier_success() {

        SupplierRequest request = new SupplierRequest();
        request.setName("Test");
        request.setEmail("test@mail.com");
        request.setPhone("123");

        Supplier supplier = new Supplier();
        supplier.setName("Test");

        when(supplierRepository.save(any(Supplier.class)))
                .thenReturn(supplier);

        SupplierResponse response = supplierService.createSupplier(request);

        assertNotNull(response);
        verify(supplierRepository).save(any(Supplier.class));
    }

    @Test
    void getById_success() {

        Supplier supplier = new Supplier();
        supplier.setId(1L);

        when(supplierRepository.findById(1L))
                .thenReturn(Optional.of(supplier));

        SupplierResponse response = supplierService.getById(1L);

        assertNotNull(response);
    }

    @Test
    void getById_shouldThrow_whenNotFound() {

        when(supplierRepository.findById(1L))
                .thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> supplierService.getById(1L));

        assertEquals("Supplier not found", ex.getMessage());
    }

    @Test
    void getAll_success() {

        when(supplierRepository.findAll())
                .thenReturn(List.of());

        List<SupplierResponse> result = supplierService.getAll();

        assertEquals(0, result.size());
    }

    @Test
    void updateSupplier_success() {

        Supplier supplier = new Supplier();
        supplier.setId(1L);

        SupplierRequest request = new SupplierRequest();
        request.setName("New");
        request.setEmail("new@mail.com");
        request.setPhone("999");

        when(supplierRepository.findById(1L))
                .thenReturn(Optional.of(supplier));

        when(supplierRepository.save(any(Supplier.class)))
                .thenReturn(supplier);

        SupplierResponse response = supplierService.updateSupplier(1L, request);

        assertEquals("New", supplier.getName());
        verify(supplierRepository).save(supplier);
    }

    @Test
    void deleteSupplier_success() {

        when(supplierRepository.existsById(1L)).thenReturn(true);

        supplierService.deleteSupplier(1L);

        verify(supplierRepository).deleteById(1L);
    }

    @Test
    void deleteSupplier_shouldThrow_whenNotFound() {

        when(supplierRepository.existsById(1L)).thenReturn(false);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> supplierService.deleteSupplier(1L));

        assertEquals("Supplier not found", ex.getMessage());
    }

    @Test
    void getSupplierProducts_success() {

        Product product = new Product();
        product.setName("Laptop");
        product.setDescription("High-end gaming laptop");

        SupplierProduct sp = new SupplierProduct();
        sp.setProduct(product);

        when(supplierRepository.existsById(1L)).thenReturn(true);
        when(supplierProductRepository.findBySupplierId(1L))
                .thenReturn(List.of(sp));

        List<ProductResponse> result = supplierService.getSupplierProducts(1L);

        assertEquals(1, result.size());

        assertEquals("Laptop", result.getFirst().getName());
        assertEquals("High-end gaming laptop", result.getFirst().getDescription());
    }

    @Test
    void getSupplierProducts_shouldThrow_whenSupplierNotFound() {

        when(supplierRepository.existsById(1L)).thenReturn(false);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> supplierService.getSupplierProducts(1L));

        assertEquals("Supplier not found", ex.getMessage());
    }

    @Test
    void addProductToSupplier_success() {

        Supplier supplier = new Supplier();
        Product product = new Product();

        when(supplierRepository.findById(1L))
                .thenReturn(Optional.of(supplier));

        when(productRepository.findById(2L))
                .thenReturn(Optional.of(product));

        when(supplierProductRepository.existsBySupplierIdAndProductId(1L, 2L))
                .thenReturn(false);

        supplierService.addProductToSupplier(1L, 2L);

        verify(supplierProductRepository).save(any(SupplierProduct.class));
    }

    @Test
    void addProductToSupplier_shouldThrow_whenSupplierNotFound() {

        when(supplierRepository.findById(1L))
                .thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> supplierService.addProductToSupplier(1L, 2L));

        assertEquals("Supplier not found", ex.getMessage());
    }

    @Test
    void addProductToSupplier_shouldThrow_whenProductNotFound() {

        when(supplierRepository.findById(1L))
                .thenReturn(Optional.of(new Supplier()));

        when(productRepository.findById(2L))
                .thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> supplierService.addProductToSupplier(1L, 2L));

        assertEquals("Product not found", ex.getMessage());
    }

    @Test
    void addProductToSupplier_shouldThrow_whenAlreadyExists() {

        when(supplierRepository.findById(1L))
                .thenReturn(Optional.of(new Supplier()));

        when(productRepository.findById(2L))
                .thenReturn(Optional.of(new Product()));

        when(supplierProductRepository.existsBySupplierIdAndProductId(1L, 2L))
                .thenReturn(true);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> supplierService.addProductToSupplier(1L, 2L));

        assertEquals("Product already assigned to supplier", ex.getMessage());
    }
}
