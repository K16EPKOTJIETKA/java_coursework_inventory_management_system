package com.example.coursework_danilov_v.mapper;

import com.example.coursework_danilov_v.dto.user.UserRequest;
import com.example.coursework_danilov_v.dto.user.UserResponse;
import com.example.coursework_danilov_v.model.Role;
import com.example.coursework_danilov_v.model.User;

public class UserMapper {

    public static UserResponse toResponse(User user) {
        if (user == null) return null;

        UserResponse dto = new UserResponse();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setEmail(user.getEmail());

        if (user.getRole() != null) {
            dto.setRole(user.getRole().getName());
        }

        return dto;
    }

    public static User toEntity(UserRequest request, Role role) {
        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPasswordHash(request.getPassword());
        user.setRole(role);
        return user;
    }
}
