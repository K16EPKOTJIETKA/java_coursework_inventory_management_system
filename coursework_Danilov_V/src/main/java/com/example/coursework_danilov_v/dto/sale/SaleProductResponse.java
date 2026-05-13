package com.example.coursework_danilov_v.dto.sale;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Schema(description = "Інформація про продукт у продажу")
public class SaleProductResponse {

    @Schema(description = "Назва продукту", example = "Laptop")
    private String productName;

    @Schema(description = "Кількість", example = "2")
    private Integer quantity;

    @Schema(description = "Ціна", example = "99.99")
    private BigDecimal price;
}
