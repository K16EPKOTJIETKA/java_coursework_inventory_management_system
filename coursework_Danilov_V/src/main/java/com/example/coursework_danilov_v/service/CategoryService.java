package com.example.coursework_danilov_v.service;

import com.example.coursework_danilov_v.dto.category.CategoryRequest;
import com.example.coursework_danilov_v.dto.category.CategoryResponse;
import com.example.coursework_danilov_v.dto.product.ProductResponse;
import com.example.coursework_danilov_v.mapper.CategoryMapper;
import com.example.coursework_danilov_v.mapper.ProductMapper;
import com.example.coursework_danilov_v.model.Category;
import com.example.coursework_danilov_v.repository.CategoryRepository;
import com.example.coursework_danilov_v.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    @Transactional
    public CategoryResponse createCategory(CategoryRequest request) {

        if (categoryRepository.findByName(request.getName()).isPresent()) {
            throw new RuntimeException("Category with this name already exists");
        }

        Category category = CategoryMapper.toEntity(request);

        Category saved = categoryRepository.save(category);

        return CategoryMapper.toResponse(saved);
    }

    public CategoryResponse getById(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Category not found"));

        return CategoryMapper.toResponse(category);
    }


    public List<CategoryResponse> getAll() {
        return categoryRepository.findAll()
                .stream()
                .map(CategoryMapper::toResponse)
                .toList();
    }

    @Transactional
    public CategoryResponse updateCategory(Long id, CategoryRequest request) {

        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Category not found"));


        categoryRepository.findByName(request.getName())
                .filter(c -> !c.getId().equals(id))
                .ifPresent(c -> {
                    throw new RuntimeException("Category with this name already exists");
                });


        category.setName(request.getName());
        category.setDescription(request.getDescription());

        Category updated = categoryRepository.save(category);

        return CategoryMapper.toResponse(updated);
    }

    @Transactional
    public void deleteCategory(Long id) {
        if (!categoryRepository.existsById(id)) {
            throw new RuntimeException("Category not found");
        }

        boolean hasProducts = productRepository.findByCategoryId(id).isPresent();

        if (hasProducts) {
            throw new RuntimeException("Cannot delete category with products");
        }
        categoryRepository.deleteById(id);
    }

    public List<ProductResponse> getCategoryProducts(Long categoryId) {

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new RuntimeException("Category not found"));

        return category.getProducts()
                .stream()
                .map(ProductMapper::toResponse)
                .toList();
    }
}
