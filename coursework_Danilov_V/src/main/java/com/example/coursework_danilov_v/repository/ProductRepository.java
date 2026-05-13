package com.example.coursework_danilov_v.repository;

import com.example.coursework_danilov_v.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {
    Optional<Product> findByName(String productName);
    Optional<Product> findByCategoryId(Long id);
}
