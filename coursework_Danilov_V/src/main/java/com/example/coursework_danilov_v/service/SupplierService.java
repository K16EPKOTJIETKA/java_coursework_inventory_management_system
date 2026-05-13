package com.example.coursework_danilov_v.service;


import com.example.coursework_danilov_v.dto.product.ProductResponse;
import com.example.coursework_danilov_v.dto.supplier.SupplierRequest;
import com.example.coursework_danilov_v.dto.supplier.SupplierResponse;
import com.example.coursework_danilov_v.mapper.ProductMapper;
import com.example.coursework_danilov_v.mapper.SupplierMapper;
import com.example.coursework_danilov_v.model.Product;
import com.example.coursework_danilov_v.model.Supplier;
import com.example.coursework_danilov_v.model.SupplierProduct;
import com.example.coursework_danilov_v.repository.ProductRepository;
import com.example.coursework_danilov_v.repository.SupplierProductRepository;
import com.example.coursework_danilov_v.repository.SupplierRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SupplierService {

    private final SupplierRepository supplierRepository;
    private final ProductRepository productRepository;
    private final SupplierProductRepository supplierProductRepository;

    @Transactional
    public SupplierResponse createSupplier(SupplierRequest request) {


        Supplier supplier = SupplierMapper.toEntity(request);

        Supplier saved = supplierRepository.save(supplier);

        return SupplierMapper.toResponse(saved);
    }

    public SupplierResponse getById(Long id) {
        Supplier supplier = supplierRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Supplier not found"));

        return SupplierMapper.toResponse(supplier);
    }


    public List<SupplierResponse> getAll() {
        return supplierRepository.findAll()
                .stream()
                .map(SupplierMapper::toResponse)
                .toList();
    }

    @Transactional
    public SupplierResponse updateSupplier(Long id, SupplierRequest request) {

        Supplier supplier = supplierRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Supplier not found"));

        supplier.setName(request.getName());
        supplier.setEmail(request.getEmail());
        supplier.setPhone(request.getPhone());

        Supplier updated = supplierRepository.save(supplier);

        return SupplierMapper.toResponse(updated);
    }

    @Transactional
    public void deleteSupplier(Long id) {
        if (!supplierRepository.existsById(id)) {
            throw new RuntimeException("Supplier not found");
        }

        supplierRepository.deleteById(id);
    }

    public List<ProductResponse> getSupplierProducts(Long supplierId) {
        if (!supplierRepository.existsById(supplierId)) {
            throw new RuntimeException("Supplier not found");
        }
        return supplierProductRepository.findBySupplierId(supplierId)
                .stream()
                .map(SupplierProduct::getProduct)
                .map(ProductMapper::toResponse)
                .toList();
    }

    @Transactional
    public void addProductToSupplier(Long supplierId, Long productId) {

        Supplier supplier = supplierRepository.findById(supplierId)
                .orElseThrow(() -> new RuntimeException("Supplier not found"));

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        boolean exists = supplierProductRepository
                .existsBySupplierIdAndProductId(supplierId, productId);

        if (exists) {
            throw new RuntimeException("Product already assigned to supplier");
        }

        SupplierProduct sp = new SupplierProduct();
        sp.setSupplier(supplier);
        sp.setProduct(product);

        supplierProductRepository.save(sp);
    }
}
