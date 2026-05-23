package com.st2i.projectsmicroservice.controller.project;

import com.st2i.projectsmicroservice.dto.project.*;
import com.st2i.projectsmicroservice.service.project.ProjectService;
import com.st2i.st2isharedrbac.annotation.RequirePermission;
import com.st2i.st2isharedrbac.core.PermissionAction;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/projects")
@RequiredArgsConstructor
public class ProjectController {

    private static final String MODULE_NAME = "gestion des projets";

    private final ProjectService projectService;

    @PostMapping
    @RequirePermission(module = MODULE_NAME, action = PermissionAction.CREATE)
    public ResponseEntity<ProjectResponseDTO> create(@Valid @RequestBody ProjectCreateDTO dto) {
        return ResponseEntity.ok(projectService.create(dto));
    }

    @PutMapping("/{id}")
    @RequirePermission(module = MODULE_NAME, action = PermissionAction.UPDATE)
    public ResponseEntity<ProjectResponseDTO> update(
            @PathVariable Long id,
            @Valid @RequestBody ProjectUpdateDTO dto
    ) {
        return ResponseEntity.ok(projectService.update(id, dto));
    }

    @GetMapping("/{id}")
    @RequirePermission(module = MODULE_NAME, action = PermissionAction.READ)
    public ResponseEntity<ProjectResponseDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(projectService.getById(id));
    }

    @GetMapping
    @RequirePermission(module = MODULE_NAME, action = PermissionAction.READ)
    public ResponseEntity<Page<ProjectResponseDTO>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "7") int size
    ) {
        return ResponseEntity.ok(projectService.getAll(page, size));
    }

    @PostMapping("/search")
    @RequirePermission(module = MODULE_NAME, action = PermissionAction.READ)
    public ResponseEntity<Page<ProjectResponseDTO>> search(
            @RequestBody ProjectSearchCriteriaDTO criteria,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "7") int size
    ) {
        return ResponseEntity.ok(projectService.search(criteria, page, size));
    }

    @DeleteMapping("/{id}")
    @RequirePermission(module = MODULE_NAME, action = PermissionAction.DELETE)
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        projectService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{projectId}/assign-team/{teamId}")
    @RequirePermission(module = MODULE_NAME, action = PermissionAction.UPDATE)
    public ResponseEntity<ProjectResponseDTO> assignTeam(
            @PathVariable Long projectId,
            @PathVariable Long teamId
    ) {
        return ResponseEntity.ok(projectService.assignTeam(projectId, teamId));
    }

    @DeleteMapping("/{projectId}/remove-team")
    @RequirePermission(module = MODULE_NAME, action = PermissionAction.UPDATE)
    public ResponseEntity<ProjectResponseDTO> removeTeam(@PathVariable Long projectId) {
        return ResponseEntity.ok(projectService.removeTeam(projectId));
    }

    @PostMapping("/{projectId}/departments/{departmentId}")
    @RequirePermission(module = MODULE_NAME, action = PermissionAction.UPDATE)
    public ResponseEntity<ProjectResponseDTO> assignDepartment(
            @PathVariable Long projectId,
            @PathVariable Long departmentId,
            @RequestParam(required = false) String assignedBy
    ) {
        return ResponseEntity.ok(projectService.assignDepartment(projectId, departmentId, assignedBy));
    }

    @DeleteMapping("/{projectId}/departments/{departmentId}")
    @RequirePermission(module = MODULE_NAME, action = PermissionAction.UPDATE)
    public ResponseEntity<ProjectResponseDTO> removeDepartment(
            @PathVariable Long projectId,
            @PathVariable Long departmentId
    ) {
        return ResponseEntity.ok(projectService.removeDepartment(projectId, departmentId));
    }

    @PatchMapping("/{projectId}/status")
    @RequirePermission(module = MODULE_NAME, action = PermissionAction.UPDATE)
    public ResponseEntity<ProjectResponseDTO> changeStatus(
            @PathVariable Long projectId,
            @Valid @RequestBody ProjectStatusUpdateDTO dto
    ) {
        return ResponseEntity.ok(projectService.changeStatus(projectId, dto));
    }

    // Internal endpoint used by department-microservice.
    // Not protected by RBAC because it is blocked from gateway using /internal/** rule or should remain service-to-service only.
    @GetMapping("/internal/departments/{departmentId}/deactivation-blocked")
    public ResponseEntity<Boolean> isDepartmentDeactivationBlocked(@PathVariable Long departmentId) {
        return ResponseEntity.ok(projectService.isDepartmentDeactivationBlocked(departmentId));
    }
}