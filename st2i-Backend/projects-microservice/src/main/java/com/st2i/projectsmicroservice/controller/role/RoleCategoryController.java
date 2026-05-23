package com.st2i.projectsmicroservice.controller.role;

import com.st2i.projectsmicroservice.dto.role.*;
import com.st2i.projectsmicroservice.service.role.RoleCategoryService;
import com.st2i.st2isharedrbac.annotation.RequirePermission;
import com.st2i.st2isharedrbac.core.PermissionAction;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/role-categories")
@RequiredArgsConstructor
public class RoleCategoryController {

    private static final String MODULE_NAME = "gestion les Catégories des roles";

    private final RoleCategoryService roleCategoryService;

    @PostMapping
    @RequirePermission(module = MODULE_NAME, action = PermissionAction.CREATE)
    public ResponseEntity<RoleCategoryResponseDTO> create(@Valid @RequestBody RoleCategoryCreateDTO dto) {
        return ResponseEntity.ok(roleCategoryService.create(dto));
    }

    @PutMapping("/{id}")
    @RequirePermission(module = MODULE_NAME, action = PermissionAction.UPDATE)
    public ResponseEntity<RoleCategoryResponseDTO> update(
            @PathVariable Long id,
            @RequestBody RoleCategoryUpdateDTO dto
    ) {
        return ResponseEntity.ok(roleCategoryService.update(id, dto));
    }

    @GetMapping("/{id}")
    @RequirePermission(module = MODULE_NAME, action = PermissionAction.READ)
    public ResponseEntity<RoleCategoryResponseDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(roleCategoryService.getById(id));
    }

    @GetMapping
    @RequirePermission(module = MODULE_NAME, action = PermissionAction.READ)
    public ResponseEntity<Page<RoleCategoryResponseDTO>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "7") int size
    ) {
        return ResponseEntity.ok(roleCategoryService.getAll(page, size));
    }

    @PostMapping("/search")
    @RequirePermission(module = MODULE_NAME, action = PermissionAction.READ)
    public ResponseEntity<Page<RoleCategoryResponseDTO>> search(
            @RequestBody RoleCategorySearchCriteriaDTO criteria,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "7") int size
    ) {
        return ResponseEntity.ok(roleCategoryService.search(criteria, page, size));
    }

    @DeleteMapping("/{id}")
    @RequirePermission(module = MODULE_NAME, action = PermissionAction.DELETE)
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        roleCategoryService.delete(id);
        return ResponseEntity.noContent().build();
    }
}