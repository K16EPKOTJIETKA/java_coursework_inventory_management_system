package com.example.coursework_danilov_v.dto.order;

import com.example.coursework_danilov_v.enums.OrderStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Schema(description = "Інформація про замовлення")
public class OrderResponse {
    @Schema(description = "ID замовлення", example = "1")
    private Long id;

    @Schema(description = "Назва постачальника", example = "Tech Supplies Ltd.")
    private String supplierName;

    @Schema(description = "Продукти у замовленні")
    private List<OrderProductResponse> products;

    @Schema(description = "Статус замовлення")
    private OrderStatus status;
}
