package com.example.coursework_danilov_v.controller;

import com.example.coursework_danilov_v.dto.user.UserRequest;
import com.example.coursework_danilov_v.dto.user.UserResponse;
import com.example.coursework_danilov_v.dto.user.UserUpdateRequest;
import com.example.coursework_danilov_v.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
@SecurityRequirement(name = "oauth2")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Users", description = "API для управління користувачами")
public class UserController {
    private final UserService userService;

    @Operation(
            summary = "Створити користувача",
            description = "Створює нового користувача в системі"
    )
    @PostMapping
    public UserResponse create(@Valid @RequestBody UserRequest request) {
        return userService.createUser(request);
    }

    @Operation(
            summary = "Отримати користувача за ID",
            description = "Повертає користувача за його унікальним ID"
    )
    @GetMapping("/id/{id}")
    public UserResponse getById(@PathVariable Long id) {
        return userService.getById(id);
    }

    @Operation(
            summary = "Отримати користувача за його логіном",
            description = "Повертає користувача за його унікальним логіном"
    )
    @GetMapping("/username/{username}")
    public UserResponse getByUsername(@PathVariable String username) {
        return userService.getByUsername(username);
    }

    @Operation(
            summary = "Отримати список користувачів",
            description = "Повертає список всіх користувачів"
    )
    @GetMapping
    public List<UserResponse> getAll() {
        return userService.getAll();
    }

    @Operation(
            summary = "Оновити користувача",
            description = "Оновлює дані користувача за ID"
    )
    @PutMapping("/{id}")
    public UserResponse update(@PathVariable Long id, @Valid @RequestBody UserUpdateRequest request) {
        return userService.updateUser(id, request);
    }

    @Operation(
            summary = "Видалити користувача",
            description = "Видаляє користувача за ID"
    )
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        userService.deleteUser(id);
    }
}
