package com.example.coursework_danilov_v.dto.product;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Schema(description = "Запит для створення або оновлення продукту")
public class ProductRequest {

    @Schema(description = "ID продукту (не обов’язковий при створенні)", example = "1")
    private Long id;

    @NotBlank(message = "Назва продукту не може бути порожньою")
    @Schema(description = "Назва продукту", example = "Laptop")
    private String name;

    @Schema(description = "Опис продукту", example = "Gaming laptop with RTX 4060")
    private String description;

    @Schema(description = "Кількість на складі", example = "50")
    private Integer quantity;

    @Schema(description = "Мінімально допустима кількість", example = "5")
    private Integer minimumAcceptableQuantity;

    @Schema(description = "Ціна продукту", example = "999.99")
    private BigDecimal price;

    @Schema(description = "ID категорії", example = "2")
    private Long categoryId;
}
