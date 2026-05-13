package com.example.coursework_danilov_v.dto.product;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Schema(description = "Відповідь з даними продукту")
public class ProductResponse {
    @Schema(description = "ID продукту", example = "1")
    private Long id;

    @Schema(description = "Назва продукту", example = "Laptop")
    private String name;

    @Schema(description = "Опис продукту", example = "Gaming laptop with RTX 4060")
    private String description;

    @Schema(description = "Кількість на складі", example = "50")
    private Integer quantity;

    @Schema(description = "Ціна", example = "999.99")
    private BigDecimal price;

    @Schema(description = "Назва категорії", example = "Electronics")
    private String categoryName;
}
