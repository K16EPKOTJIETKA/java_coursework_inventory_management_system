package com.example.coursework_danilov_v.service;

import com.example.coursework_danilov_v.dto.user.UserRequest;
import com.example.coursework_danilov_v.dto.user.UserResponse;
import com.example.coursework_danilov_v.dto.user.UserUpdateRequest;
import com.example.coursework_danilov_v.mapper.UserMapper;
import com.example.coursework_danilov_v.model.Role;
import com.example.coursework_danilov_v.model.User;
import com.example.coursework_danilov_v.repository.RoleRepository;
import com.example.coursework_danilov_v.repository.UserRepository;
import jakarta.ws.rs.core.Response;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.keycloak.admin.client.CreatedResponseUtil;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.RoleRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final Keycloak keycloak;

    @Value("${keycloak.realm}")
    private String realm;

    @Transactional
    public UserResponse createUser(UserRequest request) {

        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            throw new RuntimeException("Username already exists");
        }

        Role role = roleRepository.findById(request.getRoleId())
                .orElseThrow(() -> new RuntimeException("Role not found"));

        UserRepresentation kcUser = getUserRepresentation(request);

        Response response = keycloak.realm(realm).users().create(kcUser);

        if (response.getStatus() != 201) {
            throw new RuntimeException("Failed to create user in Keycloak. Status: " + response.getStatus());
        }
        String createdId = CreatedResponseUtil.getCreatedId(response);
        UUID kcUuid = UUID.fromString(createdId);

        User user = UserMapper.toEntity(request, role);
        user.setKeycloakId(kcUuid);
        assignRoleToKeycloakUser(createdId, role.getName());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));

        User saved = userRepository.save(user);

        return UserMapper.toResponse(saved);
    }


    public UserResponse getById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return UserMapper.toResponse(user);
    }


    public UserResponse getByUsername(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return UserMapper.toResponse(user);
    }

    public List<UserResponse> getAll() {
        return userRepository.findAll()
                .stream()
                .map(UserMapper::toResponse)
                .toList();
    }

    @Transactional
    public UserResponse updateUser(Long id, UserUpdateRequest request) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (isUsernameOrEmailTakenInKeycloak(request.getUsername(), request.getEmail(), user.getKeycloakId().toString())) {
            throw new RuntimeException("Username or Email is already taken in Keycloak");
        }

        try {
            var userResource = keycloak.realm(realm)
                    .users()
                    .get(user.getKeycloakId().toString());

            UserRepresentation kcUser = userResource.toRepresentation();
            kcUser.setUsername(request.getUsername());
            kcUser.setEmail(request.getEmail());
            userResource.update(kcUser);

        } catch (Exception e) {
            System.err.println("Keycloak update failed: " + e.getMessage());
            throw new RuntimeException("Помилка оновлення у Keycloak: " + e.getMessage());
        }

        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());

        User updated = userRepository.save(user);

        return UserMapper.toResponse(updated);
    }

    @Transactional
    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new RuntimeException("User not found");
        }
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
        String kcUuid = user.getKeycloakId().toString();
        keycloak.realm(realm).users().get(kcUuid).remove();
        userRepository.deleteById(id);
    }


    private void assignRoleToKeycloakUser(String userId, String roleName) {
        String kcRoleName = roleName.toLowerCase();

        RoleRepresentation realmRole = keycloak.realm(realm)
                .roles()
                .get(kcRoleName)
                .toRepresentation();

        keycloak.realm(realm)
                .users()
                .get(userId)
                .roles()
                .realmLevel()
                .add(List.of(realmRole));
    }

    private static @NonNull UserRepresentation getUserRepresentation(UserRequest request) {
        UserRepresentation kcUser = new UserRepresentation();
        kcUser.setUsername(request.getUsername());
        kcUser.setEmail(request.getEmail());
        kcUser.setEnabled(true);
        kcUser.setEmailVerified(true);

        CredentialRepresentation credential = new CredentialRepresentation();
        credential.setType(CredentialRepresentation.PASSWORD);
        credential.setValue(request.getPassword());
        credential.setTemporary(false);
        kcUser.setCredentials(List.of(credential));
        return kcUser;
    }

    private boolean isUsernameOrEmailTakenInKeycloak(String username, String email, String currentUserId) {
        List<UserRepresentation> byUsername = keycloak.realm(realm)
                .users()
                .searchByUsername(username, true);

        for (UserRepresentation user : byUsername) {
            if (!user.getId().equals(currentUserId)) {
                return true;
            }
        }

        List<UserRepresentation> byEmail = keycloak.realm(realm)
                .users()
                .searchByEmail(email, true);

        for (UserRepresentation user : byEmail) {
            if (!user.getId().equals(currentUserId)) {
                return true;
            }
        }

        return false;
    }
}
