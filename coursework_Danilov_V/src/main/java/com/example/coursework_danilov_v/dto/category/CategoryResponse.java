package com.example.coursework_danilov_v.dto.category;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Schema(description = "Відповідь з даними категорії")
public class CategoryResponse {
    @Schema(description = "ID категорії", example = "1")
    private Long id;

    @Schema(description = "Назва категорії", example = "Будівництво")
    private String name;

    @Schema(description = "Опис категорії", example = "Будівельні матеріали та інструменти")
    private String description;
}
