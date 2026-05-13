package com.example.coursework_danilov_v.dto.sale;


import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Schema(description = "Запит на створення продажу")
public class SaleRequest {
    @Schema(description = "Список продуктів у продажу")
    private List<SaleProductRequest> products;
}
