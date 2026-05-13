package com.example.coursework_danilov_v.dto.order;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Schema(description = "Продукт у замовленні (відповідь)")
public class OrderProductResponse {
    @Schema(description = "Назва продукту", example = "Keyboard")
    private String productName;

    @Schema(description = "Кількість", example = "5")
    private Integer quantity;

    @Schema(description = "Ціна", example = "49.99")
    private BigDecimal price;
}
