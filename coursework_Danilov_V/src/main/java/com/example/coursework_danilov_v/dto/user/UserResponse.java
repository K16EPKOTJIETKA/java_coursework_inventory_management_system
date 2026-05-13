package com.example.coursework_danilov_v.dto.user;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Schema(description = "Відповідь з даними користувача")
public class UserResponse {
    @Schema(description = "Унікальний ID", example = "1")
    private Long id;

    @Schema(description = "Ім'я користувача", example = "user123")
    private String username;

    @Schema(description = "Email", example = "user@example.com")
    private String email;

    @Schema(description = "Роль користувача", example = "ADMIN")
    private String role;
}
