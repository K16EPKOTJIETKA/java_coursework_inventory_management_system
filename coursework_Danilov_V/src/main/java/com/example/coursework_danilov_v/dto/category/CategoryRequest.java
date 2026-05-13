package com.example.coursework_danilov_v.dto.category;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Schema(description = "Запит для створення або оновлення категорії")
public class CategoryRequest {
    @Schema(description = "ID категорії (не обов’язковий при створенні)", example = "1")
    private Long id;

    @Schema(description = "Назва категорії", example = "Construction")
    private String name;

    @Schema(description = "Опис категорії", example = "Building materials and tools")
    private String description;
}
