package com.example.coursework_danilov_v.mapper;

import com.example.coursework_danilov_v.dto.category.CategoryRequest;
import com.example.coursework_danilov_v.dto.category.CategoryResponse;
import com.example.coursework_danilov_v.model.Category;

public class CategoryMapper {
    public static CategoryResponse toResponse(Category category) {
        if (category == null) return null;

        CategoryResponse dto = new CategoryResponse();
        dto.setId(category.getId());
        dto.setName(category.getName());
        dto.setDescription(category.getDescription());
        return dto;
    }

    public static Category toEntity(CategoryRequest request) {
        Category category = new Category();
        category.setName(request.getName());
        category.setDescription(request.getDescription());
        return category;
    }
}
