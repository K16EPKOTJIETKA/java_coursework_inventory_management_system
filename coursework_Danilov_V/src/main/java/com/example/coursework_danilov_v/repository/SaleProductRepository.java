package com.example.coursework_danilov_v.repository;

import com.example.coursework_danilov_v.model.SaleProduct;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SaleProductRepository extends JpaRepository<SaleProduct, Long> {
    List<SaleProduct> findBySaleId(Long saleId);
}
