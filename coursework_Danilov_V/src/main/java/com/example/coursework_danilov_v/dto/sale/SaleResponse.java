package com.example.coursework_danilov_v.dto.sale;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Schema(description = "Інформація про продаж")
public class SaleResponse {

    @Schema(description = "ID продажу", example = "1")
    private Long id;

    @Schema(description = "Логін менеджера", example = "manager1")
    private String managerLogin;

    @Schema(description = "Продукти у продажу")
    private List<SaleProductResponse> products;
}
