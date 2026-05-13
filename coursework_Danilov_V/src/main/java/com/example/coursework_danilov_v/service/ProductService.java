package com.example.coursework_danilov_v.service;

import com.example.coursework_danilov_v.dto.product.ProductRequest;
import com.example.coursework_danilov_v.dto.product.ProductResponse;
import com.example.coursework_danilov_v.mapper.ProductMapper;
import com.example.coursework_danilov_v.model.Category;
import com.example.coursework_danilov_v.model.Product;
import com.example.coursework_danilov_v.repository.CategoryRepository;
import com.example.coursework_danilov_v.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    @Transactional
    public ProductResponse createProduct(ProductRequest request) {

        if (productRepository.findByName(request.getName()).isPresent()) {
            throw new RuntimeException("Product with this name already exists");
        }

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Category not found"));

        checkPriceAndQuantity(request.getPrice(), request.getQuantity());

        if (request.getMinimumAcceptableQuantity() < 0) {
            throw new RuntimeException("Minimum quantity cannot be negative");
        }

        Product product = ProductMapper.toEntity(request, category);

        Product saved = productRepository.save(product);

        return ProductMapper.toResponse(saved);
    }

    public ProductResponse getById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        return ProductMapper.toResponse(product);
    }


    public List<ProductResponse> getAll() {
        return productRepository.findAll()
                .stream()
                .map(ProductMapper::toResponse)
                .toList();
    }

    @Transactional
    public ProductResponse updateProduct(Long id, ProductRequest request) {

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Category not found"));

        checkPriceAndQuantity(request.getPrice(), request.getQuantity());

        if (request.getMinimumAcceptableQuantity() < 0) {
            throw new RuntimeException("Minimum quantity cannot be negative");
        }

        productRepository.findByName(request.getName())
                .filter(p -> !p.getId().equals(id))
                .ifPresent(p -> {
                    throw new RuntimeException("Product with this name already exists");
                });

        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setQuantity(request.getQuantity());
        product.setCategory(category);

        Product updated = productRepository.save(product);

        return ProductMapper.toResponse(updated);
    }

    @Transactional
    public void deleteProduct(Long id) {
        if (!productRepository.existsById(id)) {
            throw new RuntimeException("Product not found");
        }

        productRepository.deleteById(id);
    }

    private void checkPriceAndQuantity(BigDecimal price, int quantity)
    {

        if (price == null) {
            throw new RuntimeException("Price cannot be null");
        }

        if (quantity < 0) {
            throw new RuntimeException("Quantity cannot be negative");
        }


        if (price.compareTo(BigDecimal.ZERO) < 0) {
            throw new RuntimeException("Price cannot be negative");
        }
    }
}

