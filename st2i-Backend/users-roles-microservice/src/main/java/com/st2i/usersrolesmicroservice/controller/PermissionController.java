package com.st2i.usersrolesmicroservice.controller;

import com.st2i.usersrolesmicroservice.DTO.permissionDTO.PermissionResponseDTO;
import com.st2i.usersrolesmicroservice.entity.PermissionAction;
import com.st2i.usersrolesmicroservice.security.rbac.RequirePermission;
import com.st2i.usersrolesmicroservice.service.Permission.PermissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/permissions")
@RequiredArgsConstructor
public class PermissionController {

    private static final String MODULE_NAME = "gestion des des modules";

    private final PermissionService permissionService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @RequirePermission(module = MODULE_NAME, action = PermissionAction.CREATE)
    public PermissionResponseDTO createPermission(
            @RequestParam PermissionAction action,
            @RequestParam Long moduleId
    ) {
        return permissionService.createPermission(action, moduleId);
    }

    @PutMapping("/{id}")
    @RequirePermission(module = MODULE_NAME, action = PermissionAction.UPDATE)
    public PermissionResponseDTO updatePermission(
            @PathVariable Long id,
            @RequestParam PermissionAction action,
            @RequestParam Long moduleId
    ) {
        return permissionService.updatePermission(id, action, moduleId);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @RequirePermission(module = MODULE_NAME, action = PermissionAction.DELETE)
    public void deletePermission(@PathVariable Long id) {
        permissionService.deletePermission(id);
    }

    @GetMapping
    @RequirePermission(module = MODULE_NAME, action = PermissionAction.READ)
    public List<PermissionResponseDTO> getAllPermissions() {
        return permissionService.getAllPermissions();
    }

    @GetMapping("/module/{moduleId}")
    @RequirePermission(module = MODULE_NAME, action = PermissionAction.READ)
    public List<PermissionResponseDTO> getPermissionsByModule(@PathVariable Long moduleId) {
        return permissionService.getPermissionsByModule(moduleId);
    }
}