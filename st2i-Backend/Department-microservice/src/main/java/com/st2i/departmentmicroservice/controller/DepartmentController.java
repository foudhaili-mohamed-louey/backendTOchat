package com.st2i.departmentmicroservice.controller;

import com.st2i.departmentmicroservice.dto.Department.CreateDepartmentRequestDTO;
import com.st2i.departmentmicroservice.dto.Department.DepartmentResponseDTO;
import com.st2i.departmentmicroservice.dto.Department.DepartmentSearchCriteria;
import com.st2i.departmentmicroservice.dto.Department.DepartmentUserResponseDTO;
import com.st2i.departmentmicroservice.dto.Department.UpdateDepartmentDTO;
import com.st2i.departmentmicroservice.service.Department.DepartmentService;
import com.st2i.st2isharedrbac.annotation.RequirePermission;
import com.st2i.st2isharedrbac.core.PermissionAction;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/departments")
@RequiredArgsConstructor
public class DepartmentController {

    private static final String MODULE_NAME = "gestion des départments";

    private final DepartmentService service;

    @PostMapping
    @RequirePermission(module = MODULE_NAME, action = PermissionAction.CREATE)
    public ResponseEntity<DepartmentResponseDTO> create(@Valid @RequestBody CreateDepartmentRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.createDepartment(dto));
    }

    @GetMapping("/{id}")
    @RequirePermission(module = MODULE_NAME, action = PermissionAction.READ)
    public ResponseEntity<DepartmentResponseDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @GetMapping("/code/{code}")
    @RequirePermission(module = MODULE_NAME, action = PermissionAction.READ)
    public ResponseEntity<DepartmentResponseDTO> getByCode(@PathVariable String code) {
        return ResponseEntity.ok(service.getByCode(code));
    }

    @GetMapping
    @RequirePermission(module = MODULE_NAME, action = PermissionAction.READ)
    public ResponseEntity<List<DepartmentResponseDTO>> getAll() {
        return ResponseEntity.ok(service.getAll());
    }

    @PostMapping("/search")
    @RequirePermission(module = MODULE_NAME, action = PermissionAction.READ)
    public ResponseEntity<Page<DepartmentResponseDTO>> search(
            @RequestBody(required = false) DepartmentSearchCriteria criteria,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size
    ) {
        if (criteria == null) {
            criteria = new DepartmentSearchCriteria();
        }
        return ResponseEntity.ok(service.searchDepartments(criteria, page, size));
    }

    @PutMapping("/{id}")
    @RequirePermission(module = MODULE_NAME, action = PermissionAction.UPDATE)
    public ResponseEntity<DepartmentResponseDTO> update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateDepartmentDTO dto
    ) {
        return ResponseEntity.ok(service.updateDepartment(id, dto));
    }

    @PatchMapping("/{id}/activate")
    @RequirePermission(module = MODULE_NAME, action = PermissionAction.UPDATE)
    public ResponseEntity<Void> activate(@PathVariable Long id) {
        service.activateDepartment(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/deactivate")
    @RequirePermission(module = MODULE_NAME, action = PermissionAction.DELETE)
    public ResponseEntity<Void> deactivate(@PathVariable Long id) {
        service.deactivateDepartment(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/active")
    @RequirePermission(module = MODULE_NAME, action = PermissionAction.READ)
    public ResponseEntity<List<DepartmentResponseDTO>> getActiveDepartments() {
        return ResponseEntity.ok(service.getActiveDepartments());
    }

    @GetMapping("/operational")
    @RequirePermission(module = MODULE_NAME, action = PermissionAction.READ)
    public ResponseEntity<List<DepartmentResponseDTO>> getOperational() {
        return ResponseEntity.ok(service.getOperationalDepartments());
    }

    @GetMapping("/operational/active")
    @RequirePermission(module = MODULE_NAME, action = PermissionAction.READ)
    public ResponseEntity<List<DepartmentResponseDTO>> getActiveOperational() {
        return ResponseEntity.ok(service.getActiveOperationalDepartments());
    }

    // Inter-service / batch endpoint kept open to avoid breaking users/projects/team Feign calls.
    @PostMapping("/batch")
    public ResponseEntity<List<DepartmentResponseDTO>> getByIds(@RequestBody List<Long> ids) {
        return ResponseEntity.ok(service.getDepartmentsByIds(ids));
    }

    // Inter-service endpoint kept open to avoid breaking department-user resolution.
    @PostMapping("/department-users/batch")
    public ResponseEntity<List<DepartmentUserResponseDTO>> getDepartmentsByUserIds(
            @RequestBody List<String> keycloakUserIds
    ) {
        return ResponseEntity.ok(service.getDepartmentsByUserIds(keycloakUserIds));
    }
}