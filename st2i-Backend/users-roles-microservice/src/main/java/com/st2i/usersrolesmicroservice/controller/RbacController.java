package com.st2i.usersrolesmicroservice.controller;

import com.st2i.usersrolesmicroservice.DTO.rbacDTO.CurrentUserPermissionsDTO;
import com.st2i.usersrolesmicroservice.entity.PermissionAction;
import com.st2i.usersrolesmicroservice.service.RBAC.RbacAuthorizationService;
import com.st2i.usersrolesmicroservice.service.RBAC.RbacService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/rbac")
@RequiredArgsConstructor
public class RbacController {

    private final RbacService rbacService;
    private final RbacAuthorizationService rbacAuthorizationService;

    @GetMapping("/me")
    public ResponseEntity<CurrentUserPermissionsDTO> getCurrentUserPermissions() {
        return ResponseEntity.ok(rbacService.getCurrentUserPermissions());
    }

    @GetMapping("/check")
    public ResponseEntity<Boolean> checkPermission(
            @RequestParam String moduleName,
            @RequestParam PermissionAction action) {

        rbacAuthorizationService.checkPermission(moduleName, action);
        return ResponseEntity.ok(true);
    }
}