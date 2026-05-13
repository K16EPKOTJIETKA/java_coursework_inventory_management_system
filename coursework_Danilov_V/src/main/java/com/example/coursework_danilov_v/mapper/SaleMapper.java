package com.example.coursework_danilov_v.mapper;

import com.example.coursework_danilov_v.dto.sale.SaleProductResponse;
import com.example.coursework_danilov_v.dto.sale.SaleResponse;
import com.example.coursework_danilov_v.model.Sale;
import com.example.coursework_danilov_v.model.SaleProduct;

import java.util.stream.Collectors;

public class SaleMapper {
    public static SaleResponse toResponse(Sale sale) {
        if (sale == null) return null;

        SaleResponse dto = new SaleResponse();
        dto.setId(sale.getId());

        if (sale.getProducts() != null) {
            dto.setProducts(sale.getProducts().stream()
                    .map(SaleMapper::toItemResponse)
                    .collect(Collectors.toList()));
        }

        if (sale.getManager() != null) {
            dto.setManagerLogin(sale.getManager().getUsername());
        }

        return dto;
    }

    private static SaleProductResponse toItemResponse(SaleProduct item) {
        SaleProductResponse dto = new SaleProductResponse();

        if (item.getProduct() != null) {
            dto.setProductName(item.getProduct().getName());
        }

        dto.setQuantity(item.getQuantity());
        dto.setPrice(item.getSalePrice());

        return dto;
    }
}
