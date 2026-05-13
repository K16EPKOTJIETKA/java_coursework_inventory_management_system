package com.example.coursework_danilov_v.controller;

import com.example.coursework_danilov_v.dto.notification.NotificationResponse;
import com.example.coursework_danilov_v.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/notifications")
@RequiredArgsConstructor
@SecurityRequirement(name = "oauth2")
@PreAuthorize("hasRole('MANAGER')")
@Tag(name = "Notifications", description = "API для управління сповіщеннями")
public class NotificationController {

    private final NotificationService notificationService;

    @Operation(
            summary = "Отримати непрочитані сповіщення",
            description = "Повертає список всіх непрочитаних повідомлень"
    )
    @GetMapping("/unread")
    public List<NotificationResponse> getUnread() {
        return notificationService.getUnreadForCurrentUser();
    }

    @Operation(
            summary = "Помітити сповіщення прочитаним",
            description = "Помічає сповіщення за даним id прочитаним"
    )
    @PutMapping("/{id}/read")
    public void markAsRead(@PathVariable Long id) {
        notificationService.markAsRead(id);
    }

    @Operation(
            summary = "Помітити всі сповіщення прочитаним",
            description = "Помічає всі сповіщення прочитаним"
    )
    @PutMapping("/read")
    public void markAsReadAll() {
        notificationService.markAsReadAll();
    }
}
