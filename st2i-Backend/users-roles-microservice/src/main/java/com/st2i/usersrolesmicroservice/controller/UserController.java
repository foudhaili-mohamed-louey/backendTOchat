package com.st2i.usersrolesmicroservice.controller;

import com.st2i.usersrolesmicroservice.DTO.userDTO.*;
import com.st2i.usersrolesmicroservice.entity.PermissionAction;
import com.st2i.usersrolesmicroservice.security.rbac.RequirePermission;
import com.st2i.usersrolesmicroservice.service.User.UserService;
import com.st2i.usersrolesmicroservice.service.SupabaseStorageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private static final String MODULE_NAME = "gestion des utilisateurs";

    private final UserService userService;
    private final SupabaseStorageService supabaseStorageService;

    @PostMapping
    @RequirePermission(module = MODULE_NAME, action = PermissionAction.CREATE)
    public ResponseEntity<UserMapperResponseDTO> createUser(
            @Valid @RequestBody UserCreateDTO dto) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(userService.createUser(dto));
    }

    @PutMapping("/{id}/admin")
    @RequirePermission(module = MODULE_NAME, action = PermissionAction.UPDATE)
    public ResponseEntity<UserMapperResponseDTO> updateUserAsAdmin(
            @PathVariable String id,
            @Valid @RequestBody UserAdminUpdateDTO dto) {
        return ResponseEntity.ok(userService.updateUserAsAdmin(id, dto));
    }

    @PutMapping("/{id}/profile")
    public ResponseEntity<UserMapperResponseDTO> updateUserProfile(
            @PathVariable String id,
            @Valid @RequestBody UserProfileUpdateDTO dto) {
        return ResponseEntity.ok(userService.updateUserProfile(id, dto));
    }

    @PostMapping("/{id}/change-password")
    public ResponseEntity<Void> changePassword(
            @PathVariable String id,
            @Valid @RequestBody UserPasswordChangeDTO dto) {
        userService.changePassword(id, dto);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/reset-password")
    @RequirePermission(module = MODULE_NAME, action = PermissionAction.UPDATE)
    public ResponseEntity<?> resetUserPassword(@PathVariable String id) {
        try {
            userService.resetUserPassword(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalStateException e) {
            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body(Map.of("message", e.getMessage()));
        }
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<Void> forgotPassword(@RequestParam String email) {
        userService.forgotPassword(email);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")
    @RequirePermission(module = MODULE_NAME, action = PermissionAction.DELETE)
    public ResponseEntity<Void> deleteUser(@PathVariable String id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/assign-role")
    @RequirePermission(module = MODULE_NAME, action = PermissionAction.UPDATE)
    public ResponseEntity<UserMapperResponseDTO> assignRole(
            @PathVariable String id,
            @RequestParam Long roleMetadataId) {
        return ResponseEntity.ok(userService.assignRoleToUser(id, roleMetadataId));
    }

    @GetMapping("/{id}")
    @RequirePermission(module = MODULE_NAME, action = PermissionAction.READ)
    public ResponseEntity<UserMapperResponseDTO> getUserById(@PathVariable String id) {
        return ResponseEntity.ok(userService.getUserById(id));
    }

    @GetMapping
    @RequirePermission(module = MODULE_NAME, action = PermissionAction.READ)
    public ResponseEntity<Page<UserMapperResponseDTO>> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "7") int size) {
        PageRequest pageable = PageRequest.of(page, size, Sort.by("lastName").ascending());
        return ResponseEntity.ok(userService.getAllUsers(pageable));
    }

    @PostMapping("/search")
    @RequirePermission(module = MODULE_NAME, action = PermissionAction.READ)
    public ResponseEntity<Page<UserMapperResponseDTO>> searchUsers(
            @RequestBody UserSearchCriteria criteria,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "7") int size) {
        PageRequest pageable = PageRequest.of(page, size, Sort.by("lastName").ascending());
        return ResponseEntity.ok(userService.searchUsers(criteria, pageable));
    }

    // Inter-service / internal-style endpoints left without RBAC to avoid breaking Feign/project/team flows.
    @GetMapping("/mapper/keycloak/{keycloakId}")
    public ResponseEntity<UserMapperResponseDTO> getByKeycloakId(
            @PathVariable String keycloakId) {
        return ResponseEntity.ok(userService.getUserMapperByKeycloakId(keycloakId));
    }

    @GetMapping("/mapper/{id}")
    public ResponseEntity<UserMapperResponseDTO> getByMapperId(
            @PathVariable Long id) {
        return ResponseEntity.ok(userService.getUserMapperById(id));
    }

    @GetMapping("/mapper/by-department/{departmentId}")
    public ResponseEntity<List<UserMapperResponseDTO>> getUsersByDepartment(
            @PathVariable Long departmentId) {
        return ResponseEntity.ok(userService.getUsersByDepartmentId(departmentId));
    }

    @PostMapping(value = "/{id}/upload-avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Map<String, String>> uploadAvatar(
            @PathVariable String id,
            @RequestPart("file") MultipartFile file) {
        String publicUrl = supabaseStorageService.uploadAvatar(file);
        userService.updatePhotoUrl(id, publicUrl);
        return ResponseEntity.ok(Map.of("photoUrl", publicUrl));
    }

    @PostMapping("/batch")
    public ResponseEntity<List<UserMapperResponseDTO>> getUsersByIds(
            @RequestBody List<String> keycloakIds) {
        return ResponseEntity.ok(userService.getUsersByKeycloakIds(keycloakIds));
    }

    @GetMapping("/professions")
    public ResponseEntity<List<String>> getAllProfessions() {
        return ResponseEntity.ok(userService.getAllProfessions());
    }

    @PostMapping("/search/prioritized")
    @RequirePermission(module = MODULE_NAME, action = PermissionAction.READ)
    public ResponseEntity<Page<UserMapperResponseDTO>> searchUsersPrioritized(
            @RequestBody UserPrioritizedSearchRequest request,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "7") int size) {

        PageRequest pageable = PageRequest.of(page, size, Sort.by("lastName").ascending());

        return ResponseEntity.ok(
                userService.searchUsersPrioritized(request, pageable)
        );
    }
}