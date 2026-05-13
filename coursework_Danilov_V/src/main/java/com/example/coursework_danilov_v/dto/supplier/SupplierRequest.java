package com.example.coursework_danilov_v.dto.supplier;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Schema(description = "Запит для створення або оновлення постачальника")
public class SupplierRequest {
    @Schema(description = "Назва постачальника", example = "Tech Supplies Ltd.")
    private String name;

    @NotBlank(message = "Email не може бути порожнім")
    @Email(message = "Неправильний формат email")
    @Schema(description = "Email постачальника", example = "supplier@example.com")
    private String email;

    @Schema(description = "Телефон", example = "+380991234567")
    private String phone;
}
