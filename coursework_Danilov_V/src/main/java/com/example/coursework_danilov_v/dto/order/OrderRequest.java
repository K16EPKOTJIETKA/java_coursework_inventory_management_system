package com.example.coursework_danilov_v.dto.order;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Schema(description = "Запит на створення замовлення постачальнику")
public class OrderRequest {
    @Schema(description = "Список продуктів у замовленні")
    private List<OrderProductRequest> products;
}
