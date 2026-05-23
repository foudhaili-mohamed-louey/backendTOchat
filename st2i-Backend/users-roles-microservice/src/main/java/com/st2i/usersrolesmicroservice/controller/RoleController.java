package com.st2i.usersrolesmicroservice.controller;

import com.st2i.usersrolesmicroservice.DTO.roleDTO.RoleRequestDTO;
import com.st2i.usersrolesmicroservice.DTO.roleDTO.RoleResponseDTO;
import com.st2i.usersrolesmicroservice.DTO.roleDTO.RoleSearchCriteria;
import com.st2i.usersrolesmicroservice.entity.PermissionAction;
import com.st2i.usersrolesmicroservice.security.rbac.RequirePermission;
import com.st2i.usersrolesmicroservice.service.Role.RoleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/roles")
@RequiredArgsConstructor
public class RoleController {

    private static final String MODULE_NAME = "gestion des roles";

    private final RoleService roleService;

    // ===== CREATE =====
    // POST /api/roles
    @PostMapping
    @RequirePermission(module = MODULE_NAME, action = PermissionAction.CREATE)
    public ResponseEntity<RoleResponseDTO> createRole(
            @Valid @RequestBody RoleRequestDTO dto) {

        RoleResponseDTO created = roleService.createRole(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // ===== UPDATE =====
    // PUT /api/roles/{name}
    @PutMapping("/{name}")
    @RequirePermission(module = MODULE_NAME, action = PermissionAction.UPDATE)
    public ResponseEntity<RoleResponseDTO> updateRole(
            @PathVariable String name,
            @Valid @RequestBody RoleRequestDTO dto) {

        RoleResponseDTO updated = roleService.updateRole(name, dto);
        return ResponseEntity.ok(updated);
    }

    // ===== DELETE =====
    // DELETE /api/roles/{name}
    @DeleteMapping("/{name}")
    @RequirePermission(module = MODULE_NAME, action = PermissionAction.DELETE)
    public ResponseEntity<Void> deleteRole(@PathVariable String name) {

        roleService.deleteRole(name);
        return ResponseEntity.noContent().build();
    }

    // ===== GET ALL =====
    // GET /api/roles
    @GetMapping
    @RequirePermission(module = MODULE_NAME, action = PermissionAction.READ)
    public ResponseEntity<List<RoleResponseDTO>> getRoles() {

        List<RoleResponseDTO> roles = roleService.getRoles();
        return ResponseEntity.ok(roles);
    }

    // ===== SEARCH + PAGINATION =====
    // GET /api/roles/search?page=0&size=5&name=a&isSystemRole=true
    @GetMapping("/search")
    @RequirePermission(module = MODULE_NAME, action = PermissionAction.READ)
    public ResponseEntity<Page<RoleResponseDTO>> searchRoles(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Boolean isSystemRole) {

        RoleSearchCriteria criteria = RoleSearchCriteria.builder()
                .name(name)
                .isSystemRole(isSystemRole)
                .build();

        PageRequest pageable = PageRequest.of(page, size, Sort.by("level").ascending());

        Page<RoleResponseDTO> result = roleService.searchRoles(criteria, pageable);
        return ResponseEntity.ok(result);
    }

    // ===== GET MANAGEABLE ROLES =====
    // GET /api/roles/manageable
    @GetMapping("/manageable")
    @RequirePermission(module = MODULE_NAME, action = PermissionAction.READ)
    public ResponseEntity<List<RoleResponseDTO>> getManageableRoles() {

        List<RoleResponseDTO> roles = roleService.getManageableRoles();
        return ResponseEntity.ok(roles);
    }

    // ===== GET BY NAME =====
    // GET /api/roles/{name}
    @GetMapping("/{name}")
    @RequirePermission(module = MODULE_NAME, action = PermissionAction.READ)
    public ResponseEntity<RoleResponseDTO> getRoleByName(
            @PathVariable String name) {

        RoleResponseDTO role = roleService.getRoleByName(name);
        return ResponseEntity.ok(role);
    }
}