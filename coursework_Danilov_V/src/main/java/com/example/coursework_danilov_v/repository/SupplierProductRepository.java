package com.example.coursework_danilov_v.repository;

import com.example.coursework_danilov_v.model.SupplierProduct;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SupplierProductRepository extends JpaRepository<SupplierProduct, Long> {
    List<SupplierProduct> findBySupplierId(Long supplierId);
    boolean existsBySupplierIdAndProductId(Long supplierId, Long productId);
}
