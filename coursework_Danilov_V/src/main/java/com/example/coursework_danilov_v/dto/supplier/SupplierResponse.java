package com.example.coursework_danilov_v.dto.supplier;

import com.example.coursework_danilov_v.dto.product.ProductResponse;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Schema(description = "Відповідь з даними постачальника")
public class SupplierResponse {
    @Schema(description = "ID постачальника", example = "1")
    private Long id;

    @Schema(description = "Назва постачальника", example = "Tech Supplies Ltd.")
    private String name;

    @Schema(description = "Email", example = "supplier@example.com")
    private String email;

    @Schema(description = "Телефон", example = "+380991234567")
    private String phone;

    @Schema(description = "Список продуктів постачальника")
    private List<ProductResponse> products;
}
