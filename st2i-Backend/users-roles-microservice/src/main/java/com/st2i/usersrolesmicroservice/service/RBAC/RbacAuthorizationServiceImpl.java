package com.st2i.usersrolesmicroservice.service.RBAC;

import com.st2i.usersrolesmicroservice.entity.Permission;
import com.st2i.usersrolesmicroservice.entity.PermissionAction;
import com.st2i.usersrolesmicroservice.entity.RoleMetadata;
import com.st2i.usersrolesmicroservice.entity.RolePermission;
import com.st2i.usersrolesmicroservice.exception.ForbiddenException;
import com.st2i.usersrolesmicroservice.repository.PermissionRepository;
import com.st2i.usersrolesmicroservice.repository.RoleMetadataRepository;
import com.st2i.usersrolesmicroservice.repository.RolePermissionRepository;
import com.st2i.usersrolesmicroservice.security.JwtUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.file.AccessDeniedException;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RbacAuthorizationServiceImpl implements RbacAuthorizationService {

    private static final String SUPER_ADMIN = "SUPER_ADMIN";

    private final RoleMetadataRepository roleMetadataRepository;
    private final RolePermissionRepository rolePermissionRepository;


    @Override
    public boolean hasPermission(String moduleName, PermissionAction action) {
        RoleMetadata currentRole = getCurrentUserRole();

        if (isSuperAdmin(currentRole)) {
            return true;
        }

        List<RolePermission> rolePermissions =
                rolePermissionRepository.findByRoleMetadataId(currentRole.getId());

        return rolePermissions.stream()
                .anyMatch(rp -> matchesPermission(rp, moduleName, action));
    }

    @Override
    public void checkPermission(String moduleName, PermissionAction action) {
        if (!hasPermission(moduleName, action)) {
            throw new ForbiddenException(
                    "Access denied: missing permission " + action + " on module " + moduleName
            );
        }
    }

    private boolean matchesPermission(RolePermission rolePermission,
                                      String moduleName,
                                      PermissionAction action) {

        if (rolePermission == null || rolePermission.getPermission() == null) {
            return false;
        }

        Permission permission = rolePermission.getPermission();

        if (permission.getModule() == null) {
            return false;
        }

        return permission.getAction() == action
                && permission.getModule().getName().equalsIgnoreCase(moduleName);
    }

    private boolean isSuperAdmin(RoleMetadata role) {
        return role != null
                && Boolean.TRUE.equals(role.getIsSystemRole())
                && SUPER_ADMIN.equalsIgnoreCase(role.getName());
    }

    private RoleMetadata getCurrentUserRole() {
        String roleName = JwtUtils.getPrimaryRole();

        if (roleName == null || roleName.isBlank()) {
            throw new RuntimeException("Cannot determine current user role from token");
        }

        return roleMetadataRepository.findByName(roleName)
                .orElseThrow(() -> new RuntimeException(
                        "Role metadata not found for current user role: " + roleName
                ));
    }
}