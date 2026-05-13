package com.example.coursework_danilov_v.service;

import com.example.coursework_danilov_v.model.User;
import com.example.coursework_danilov_v.repository.UserRepository;
import com.example.coursework_danilov_v.security.CustomUserDetails;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.Collections;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class SecurityServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private SecurityService securityService;

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void getCurrentUser_success() {
        UUID keycloakId = UUID.randomUUID();
        User user = new User();
        user.setId(1L);
        user.setKeycloakId(keycloakId);

        Jwt jwt = mock(Jwt.class);
        when(jwt.getSubject()).thenReturn(keycloakId.toString());

        Authentication authentication = new UsernamePasswordAuthenticationToken(
                jwt,
                null,
                Collections.emptyList()
        );

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);

        when(userRepository.findByKeycloakId(keycloakId)).thenReturn(Optional.of(user));

        User result = securityService.getCurrentUser();

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals(keycloakId, result.getKeycloakId());
        verify(userRepository, times(1)).findByKeycloakId(keycloakId);
    }

    @Test
    void getCurrentUser_UserNotFound_ThrowsException() {
        UUID keycloakId = UUID.randomUUID();
        Jwt jwt = mock(Jwt.class);
        when(jwt.getSubject()).thenReturn(keycloakId.toString());

        Authentication authentication = new UsernamePasswordAuthenticationToken(jwt, null);
        SecurityContextHolder.getContext().setAuthentication(authentication);

        when(userRepository.findByKeycloakId(keycloakId)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> securityService.getCurrentUser());
    }
}
