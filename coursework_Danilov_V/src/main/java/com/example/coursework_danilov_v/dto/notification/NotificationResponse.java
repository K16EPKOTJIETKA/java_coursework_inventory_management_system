package com.example.coursework_danilov_v.dto.notification;

import com.example.coursework_danilov_v.model.User;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Schema(description = "Інформація про сповіщення")
public class NotificationResponse {
    @Schema(description = "ID сповіщення", example = "1")
    private Long id;

    @Schema(description = "Текст сповіщення", example = "Товар поповнено")
    private String message;

    @Schema(description = "Статус сповіщення (чи проситано)", example = "true")
    private boolean isRead;

    @Schema(description = "Отримувач сповіщення", example = "manager1")
    private String username;
}
