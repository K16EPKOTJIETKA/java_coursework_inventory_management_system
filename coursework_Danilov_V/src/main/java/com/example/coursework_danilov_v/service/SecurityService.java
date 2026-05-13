package com.example.coursework_danilov_v.service;

import com.example.coursework_danilov_v.model.User;
import com.example.coursework_danilov_v.repository.UserRepository;
import com.example.coursework_danilov_v.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SecurityService {
private final UserRepository userRepository;

    public User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof Jwt jwt) {
            String keycloakId = jwt.getSubject();

            return userRepository.findByKeycloakId(UUID.fromString(keycloakId))
                    .orElseThrow(() -> new RuntimeException("User not found in local database with Keycloak ID: " + keycloakId));
        }

        throw new RuntimeException("Could not find authenticated user in Security Context");
    }
}
