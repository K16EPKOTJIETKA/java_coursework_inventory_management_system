package com.example.coursework_danilov_v.dto.user;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Schema(description = "Запит для створення або оновлення користувача")
public class UserUpdateRequest {
    @NotBlank(message = "Ім'я користувача не може бути порожнім")
    @Schema(description = "Ім'я користувача", example = "user123")
    private String username;

    @NotBlank(message = "Email не може бути порожнім")
    @Email(message = "Неправильний формат email")
    @Schema(description = "Email користувача", example = "user@example.com")
    private String email;
}
