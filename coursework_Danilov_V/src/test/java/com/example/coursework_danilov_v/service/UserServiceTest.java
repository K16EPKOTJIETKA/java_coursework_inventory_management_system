package com.example.coursework_danilov_v.service;

import com.example.coursework_danilov_v.dto.user.UserRequest;
import com.example.coursework_danilov_v.dto.user.UserResponse;
import com.example.coursework_danilov_v.dto.user.UserUpdateRequest;
import com.example.coursework_danilov_v.model.Role;
import com.example.coursework_danilov_v.model.User;
import com.example.coursework_danilov_v.repository.RoleRepository;
import com.example.coursework_danilov_v.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.resource.*;
import org.keycloak.representations.idm.RoleRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import jakarta.ws.rs.core.Response;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private Keycloak keycloak;

    @InjectMocks
    private UserService userService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(userService, "realm", "my-realm");
    }

    @Test
    void createUser_success() {

        UserRequest request = new UserRequest();
        request.setUsername("john");
        request.setPassword("1234");
        request.setRoleId(1L);

        Role role = new Role();
        role.setId(1L);
        role.setName("USER");

        UUID kcUuid = UUID.randomUUID();
        User savedUser = new User();
        savedUser.setUsername("john");
        savedUser.setKeycloakId(kcUuid);

        when(userRepository.findByUsername("john")).thenReturn(Optional.empty());
        when(roleRepository.findById(1L)).thenReturn(Optional.of(role));
        when(passwordEncoder.encode("1234")).thenReturn("encoded");
        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        RealmResource realmResource = mock(RealmResource.class);
        UsersResource usersResource = mock(UsersResource.class);
        UserResource userResource = mock(UserResource.class);
        RolesResource rolesResource = mock(RolesResource.class);
        RoleResource roleResource = mock(RoleResource.class);
        RoleMappingResource roleMappingResource = mock(RoleMappingResource.class);

        RoleRepresentation roleRep = new RoleRepresentation();
        roleRep.setName("USER");

        when(keycloak.realm(any())).thenReturn(realmResource);
        when(realmResource.users()).thenReturn(usersResource);
        when(usersResource.get(anyString())).thenReturn(userResource);

        when(realmResource.roles()).thenReturn(rolesResource);
        when(rolesResource.get(anyString())).thenReturn(roleResource);
        when(roleResource.toRepresentation()).thenReturn(roleRep);

        when(userResource.roles()).thenReturn(roleMappingResource);
        when(roleMappingResource.realmLevel()).thenReturn(mock(RoleScopeResource.class));

        Response kcResponse = Response.status(201)
                .header("Location", "http://localhost/users/" + kcUuid)
                .build();
        when(usersResource.create(any())).thenReturn(kcResponse);

        UserResponse response = userService.createUser(request);

        assertNotNull(response);
        assertEquals("john", response.getUsername());

        verify(passwordEncoder).encode("1234");
        verify(userRepository).save(any(User.class));
        verify(usersResource).create(any());
    }

    @Test
    void createUser_shouldThrow_whenUsernameExists() {

        UserRequest request = new UserRequest();
        request.setUsername("john");

        when(userRepository.findByUsername("john"))
                .thenReturn(Optional.of(new User()));

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> userService.createUser(request));

        assertEquals("Username already exists", ex.getMessage());
    }

    @Test
    void createUser_shouldThrow_whenRoleNotFound() {

        UserRequest request = new UserRequest();
        request.setUsername("john");
        request.setRoleId(1L);

        when(userRepository.findByUsername("john"))
                .thenReturn(Optional.empty());

        when(roleRepository.findById(1L))
                .thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> userService.createUser(request));

        assertEquals("Role not found", ex.getMessage());
    }

    @Test
    void getById_success() {

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(new User()));

        UserResponse response = userService.getById(1L);

        assertNotNull(response);
    }

    @Test
    void getById_shouldThrow_whenNotFound() {

        when(userRepository.findById(1L))
                .thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> userService.getById(1L));

        assertEquals("User not found", ex.getMessage());
    }

    @Test
    void getByUsername_success() {

        when(userRepository.findByUsername("user"))
                .thenReturn(Optional.of(new User()));

        UserResponse response = userService.getByUsername("user");

        assertNotNull(response);
    }

    @Test
    void getByUsername_shouldThrow_whenNotFound() {

        when(userRepository.findByUsername("user"))
                .thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> userService.getByUsername("user"));

        assertEquals("User not found", ex.getMessage());
    }

    @Test
    void getAll_success() {

        when(userRepository.findAll())
                .thenReturn(List.of(new User(), new User()));

        List<UserResponse> result = userService.getAll();

        assertEquals(2, result.size());
    }

    @Test
    void updateUser_success() {

        UUID kcUuid = UUID.randomUUID();
        User user = new User();
        user.setId(1L);
        user.setKeycloakId(kcUuid);
        user.setUsername("oldName");
        user.setEmail("old@email.com");

        UserUpdateRequest request = new UserUpdateRequest();
        request.setUsername("newName");
        request.setEmail("new@email.com");

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        RealmResource realmResource = mock(RealmResource.class);
        UsersResource usersResource = mock(UsersResource.class);
        when(keycloak.realm(any())).thenReturn(realmResource);
        when(realmResource.users()).thenReturn(usersResource);

        UserResource userResource = mock(UserResource.class);
        UserRepresentation kcUserRep = new UserRepresentation();
        kcUserRep.setId(kcUuid.toString());
        kcUserRep.setUsername("oldName");

        when(usersResource.get(kcUuid.toString())).thenReturn(userResource);
        when(userResource.toRepresentation()).thenReturn(kcUserRep);

        UserResponse response = userService.updateUser(1L, request);

        assertNotNull(response);
        assertEquals("newName", user.getUsername());
        assertEquals("new@email.com", user.getEmail());

        verify(userResource).update(any(UserRepresentation.class));
        verify(userRepository).save(user);
    }

    @Test
    void updateUser_shouldThrow_whenNotFound() {

        when(userRepository.findById(1L))
                .thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> userService.updateUser(1L, new UserUpdateRequest()));

        assertEquals("User not found", ex.getMessage());
    }

    @Test
    void deleteUser_success() {

        Long userId = 1L;
        UUID kcUuid = UUID.randomUUID();
        User user = new User();
        user.setId(userId);
        user.setKeycloakId(kcUuid);

        when(userRepository.existsById(userId)).thenReturn(true);
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        RealmResource realmResource = mock(RealmResource.class);
        UsersResource usersResource = mock(UsersResource.class);
        UserResource userResource = mock(UserResource.class);

        when(keycloak.realm(any())).thenReturn(realmResource);
        when(realmResource.users()).thenReturn(usersResource);
        when(usersResource.get(kcUuid.toString())).thenReturn(userResource);

        userService.deleteUser(userId);

        verify(userResource).remove();
        verify(userRepository).deleteById(userId);
    }

    @Test
    void deleteUser_shouldThrow_whenNotFound() {

        when(userRepository.existsById(1L)).thenReturn(false);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> userService.deleteUser(1L));

        assertEquals("User not found", ex.getMessage());
    }
}
