package com.example.coursework_danilov_v.dto.user;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Schema(description = "Запит для створення користувача")
public class UserRequest {

    @NotBlank(message = "Ім'я користувача не може бути порожнім")
    @Schema(description = "Ім'я користувача", example = "user123")
    private String username;

    @NotBlank(message = "Email не може бути порожнім")
    @Email(message = "Неправильний формат email")
    @Schema(description = "Email користувача", example = "user@example.com")
    private String email;

    @Size(min = 8, max = 20, message = "Пароль повинен містити від 8 до 20 символів")
    @Schema(description = "Пароль користувача", example = "securePassword123")
    private String password;

    @NotNull(message = "Корситувач повинен мати роль")
    @Schema(description = "ID ролі користувача", example = "1")
    private Long roleId;
}
