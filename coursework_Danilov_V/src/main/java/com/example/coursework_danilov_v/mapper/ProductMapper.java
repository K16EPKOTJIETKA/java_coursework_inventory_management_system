package com.example.coursework_danilov_v.mapper;

import com.example.coursework_danilov_v.dto.product.ProductRequest;
import com.example.coursework_danilov_v.dto.product.ProductResponse;
import com.example.coursework_danilov_v.model.Category;
import com.example.coursework_danilov_v.model.Product;

public class ProductMapper {
    public static ProductResponse toResponse(Product product) {
        if (product == null) return null;

        ProductResponse dto = new ProductResponse();
        dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setDescription(product.getDescription());
        dto.setQuantity(product.getQuantity());
        dto.setPrice(product.getPrice());

        if (product.getCategory() != null) {
            dto.setCategoryName(product.getCategory().getName());
        }

        return dto;
    }

    public static Product toEntity(ProductRequest request, Category category) {
        Product product = new Product();
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setQuantity(request.getQuantity());
        product.setMinimumAcceptableQuantity(request.getMinimumAcceptableQuantity());
        product.setPrice(request.getPrice());
        product.setCategory(category);
        return product;
    }
}
