package com.st2i.projectsmicroservice.controller.role;

import com.st2i.projectsmicroservice.dto.role.*;
import com.st2i.projectsmicroservice.service.role.ProjectRoleService;
import com.st2i.st2isharedrbac.annotation.RequirePermission;
import com.st2i.st2isharedrbac.core.PermissionAction;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/project-roles")
@RequiredArgsConstructor
public class ProjectRoleController {

    private static final String MODULE_NAME = "gestion les roles des projets";

    private final ProjectRoleService projectRoleService;

    @PostMapping
    @RequirePermission(module = MODULE_NAME, action = PermissionAction.CREATE)
    public ResponseEntity<ProjectRoleResponseDTO> create(@Valid @RequestBody ProjectRoleCreateDTO dto) {
        return ResponseEntity.ok(projectRoleService.create(dto));
    }

    @PutMapping("/{id}")
    @RequirePermission(module = MODULE_NAME, action = PermissionAction.UPDATE)
    public ResponseEntity<ProjectRoleResponseDTO> update(
            @PathVariable Long id,
            @Valid @RequestBody ProjectRoleUpdateDTO dto
    ) {
        return ResponseEntity.ok(projectRoleService.update(id, dto));
    }

    @GetMapping("/{id}")
    @RequirePermission(module = MODULE_NAME, action = PermissionAction.READ)
    public ResponseEntity<ProjectRoleResponseDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(projectRoleService.getById(id));
    }

    @GetMapping
    @RequirePermission(module = MODULE_NAME, action = PermissionAction.READ)
    public ResponseEntity<Page<ProjectRoleResponseDTO>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "7") int size
    ) {
        return ResponseEntity.ok(projectRoleService.getAll(page, size));
    }

    @PostMapping("/search")
    @RequirePermission(module = MODULE_NAME, action = PermissionAction.READ)
    public ResponseEntity<Page<ProjectRoleResponseDTO>> search(
            @RequestBody ProjectRoleSearchCriteriaDTO criteria,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "7") int size
    ) {
        return ResponseEntity.ok(projectRoleService.search(criteria, page, size));
    }

    @DeleteMapping("/{id}")
    @RequirePermission(module = MODULE_NAME, action = PermissionAction.DELETE)
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        projectRoleService.delete(id);
        return ResponseEntity.noContent().build();
    }
}