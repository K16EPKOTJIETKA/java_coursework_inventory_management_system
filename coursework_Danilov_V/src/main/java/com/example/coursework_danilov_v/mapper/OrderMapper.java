package com.example.coursework_danilov_v.mapper;

import com.example.coursework_danilov_v.dto.order.OrderProductResponse;
import com.example.coursework_danilov_v.dto.order.OrderResponse;
import com.example.coursework_danilov_v.model.Order;
import com.example.coursework_danilov_v.model.OrderProduct;

import java.util.stream.Collectors;

public class OrderMapper {
    public static OrderResponse toResponse(Order order) {
        if (order == null) return null;

        OrderResponse dto = new OrderResponse();
        dto.setId(order.getId());

        if (order.getSupplier() != null) {
            dto.setSupplierName(order.getSupplier().getName());
        }

        if (order.getProducts() != null) {
            dto.setProducts(order.getProducts().stream()
                    .map(OrderMapper::toItemResponse)
                    .collect(Collectors.toList()));
        }
        dto.setStatus(order.getStatus());
        return dto;
    }

    private static OrderProductResponse toItemResponse(OrderProduct item) {
        OrderProductResponse dto = new OrderProductResponse();

        if (item.getProduct() != null) {
            dto.setProductName(item.getProduct().getName());
        }

        dto.setQuantity(item.getQuantity());
        dto.setPrice(item.getOrderPrice());

        return dto;
    }
}
