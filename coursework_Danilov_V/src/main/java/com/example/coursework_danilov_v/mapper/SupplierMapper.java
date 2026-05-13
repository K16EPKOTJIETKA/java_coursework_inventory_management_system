package com.example.coursework_danilov_v.mapper;

import com.example.coursework_danilov_v.dto.supplier.SupplierRequest;
import com.example.coursework_danilov_v.dto.supplier.SupplierResponse;
import com.example.coursework_danilov_v.model.Supplier;

public class SupplierMapper {

    public static SupplierResponse toResponse(Supplier supplier) {
        if (supplier == null) return null;

        SupplierResponse dto = new SupplierResponse();
        dto.setId(supplier.getId());
        dto.setName(supplier.getName());
        dto.setEmail(supplier.getEmail());
        dto.setPhone(supplier.getPhone());

        if (supplier.getProducts() != null) {
            dto.setProducts(
                    supplier.getProducts().stream()
                            .map(sp -> ProductMapper.toResponse(sp.getProduct()))
                            .toList()
            );
        }



        return dto;
    }

    public static Supplier toEntity(SupplierRequest request) {
        Supplier supplier = new Supplier();
        supplier.setName(request.getName());
        supplier.setEmail(request.getEmail());
        supplier.setPhone(request.getPhone());
        return supplier;
    }
}
