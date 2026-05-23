package com.st2i.usersrolesmicroservice.controller;

import com.st2i.usersrolesmicroservice.DTO.rolePermissionDTO.RolePermissionRequestDTO;
import com.st2i.usersrolesmicroservice.DTO.rolePermissionDTO.RolePermissionResponseDTO;
import com.st2i.usersrolesmicroservice.entity.PermissionAction;
import com.st2i.usersrolesmicroservice.security.rbac.RequirePermission;
import com.st2i.usersrolesmicroservice.service.RolePermission.RolePermissionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/role-permissions")
@RequiredArgsConstructor
public class RolePermissionController {

    private static final String MODULE_NAME = "gestion des roles";

    private final RolePermissionService rolePermissionService;

    // ===== ASSIGN / SYNC PERMISSIONS =====
    // POST /api/role-permissions
    @PostMapping
    @RequirePermission(module = MODULE_NAME, action = PermissionAction.UPDATE)
    public ResponseEntity<RolePermissionResponseDTO> assignPermissions(
            @Valid @RequestBody RolePermissionRequestDTO dto) {

        RolePermissionResponseDTO response = rolePermissionService.assignPermissionsToRole(dto);
        return ResponseEntity.ok(response);
    }

    // ===== GET BY ROLE =====
    // GET /api/role-permissions/{roleMetadataId}
    @GetMapping("/{roleMetadataId}")
    @RequirePermission(module = MODULE_NAME, action = PermissionAction.READ)
    public ResponseEntity<RolePermissionResponseDTO> getPermissionsByRole(
            @PathVariable Long roleMetadataId) {

        RolePermissionResponseDTO response = rolePermissionService.getPermissionsByRole(roleMetadataId);
        return ResponseEntity.ok(response);
    }

    // ===== DELETE ALL BY ROLE =====
    // DELETE /api/role-permissions/{roleMetadataId}
    @DeleteMapping("/{roleMetadataId}")
    @RequirePermission(module = MODULE_NAME, action = PermissionAction.DELETE)
    public ResponseEntity<Void> deletePermissionsByRole(
            @PathVariable Long roleMetadataId) {

        rolePermissionService.deletePermissionsByRole(roleMetadataId);
        return ResponseEntity.noContent().build();
    }

    // ===== REMOVE ONE PERMISSION =====
    // DELETE /api/role-permissions/{roleMetadataId}/{permissionId}
    @DeleteMapping("/{roleMetadataId}/{permissionId}")
    @RequirePermission(module = MODULE_NAME, action = PermissionAction.DELETE)
    public ResponseEntity<Void> removePermissionFromRole(
            @PathVariable Long roleMetadataId,
            @PathVariable Long permissionId) {

        rolePermissionService.removePermissionFromRole(roleMetadataId, permissionId);
        return ResponseEntity.noContent().build();
    }
}