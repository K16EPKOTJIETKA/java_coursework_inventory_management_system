package com.example.coursework_danilov_v.dto.sale;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Schema(description = "Запит для додавання продукту до продажу")
public class SaleProductRequest {
    @Schema(description = "ID продукту", example = "1")
    private Long productId;

    @Schema(description = "Кількість", example = "5")
    private Integer quantity;

    @Schema(description = "Ціна за одиницю", example = "99.99")
    private BigDecimal price;
}
