package com.st2i.usersrolesmicroservice.service.RBAC;

import com.st2i.usersrolesmicroservice.DTO.rbacDTO.CurrentUserPermissionsDTO;
import com.st2i.usersrolesmicroservice.entity.Permission;
import com.st2i.usersrolesmicroservice.entity.RoleMetadata;
import com.st2i.usersrolesmicroservice.entity.RolePermission;
import com.st2i.usersrolesmicroservice.repository.PermissionRepository;
import com.st2i.usersrolesmicroservice.repository.RoleMetadataRepository;
import com.st2i.usersrolesmicroservice.repository.RolePermissionRepository;
import com.st2i.usersrolesmicroservice.security.JwtUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RbacServiceImpl implements RbacService {

    private static final String SUPER_ADMIN = "SUPER_ADMIN";

    private final RoleMetadataRepository roleMetadataRepository;
    private final RolePermissionRepository rolePermissionRepository;
    private final PermissionRepository permissionRepository;

    @Override
    public CurrentUserPermissionsDTO getCurrentUserPermissions() {
        RoleMetadata currentRole = getCurrentUserRole();

        Map<String, List<String>> permissionsByModule;

        if (isSuperAdmin(currentRole)) {
            permissionsByModule = getAllPermissionsGroupedByModule();
        } else {
            permissionsByModule = getAssignedPermissionsGroupedByModule(currentRole.getId());
        }

        return CurrentUserPermissionsDTO.builder()
                .roleMetadataId(currentRole.getId())
                .roleName(currentRole.getName())
                .roleLevel(currentRole.getLevel())
                .isSystemRole(currentRole.getIsSystemRole())
                .permissions(permissionsByModule)
                .build();
    }

    private boolean isSuperAdmin(RoleMetadata role) {
        return role != null
                && Boolean.TRUE.equals(role.getIsSystemRole())
                && SUPER_ADMIN.equalsIgnoreCase(role.getName());
    }

    private Map<String, List<String>> getAssignedPermissionsGroupedByModule(Long roleMetadataId) {
        List<RolePermission> rolePermissions =
                rolePermissionRepository.findByRoleMetadataId(roleMetadataId);

        Map<String, List<String>> permissionsByModule = new LinkedHashMap<>();

        for (RolePermission rp : rolePermissions) {
            if (rp.getPermission() == null || rp.getPermission().getModule() == null) {
                continue;
            }

            String moduleName = rp.getPermission().getModule().getName();
            String action = rp.getPermission().getAction().name();

            permissionsByModule
                    .computeIfAbsent(moduleName, key -> new ArrayList<>())
                    .add(action);
        }

        return normalizePermissionsMap(permissionsByModule);
    }

    private Map<String, List<String>> getAllPermissionsGroupedByModule() {
        List<Permission> permissions = permissionRepository.findAll();

        Map<String, List<String>> permissionsByModule = new LinkedHashMap<>();

        for (Permission permission : permissions) {
            if (permission == null || permission.getModule() == null) {
                continue;
            }

            String moduleName = permission.getModule().getName();
            String action = permission.getAction().name();

            permissionsByModule
                    .computeIfAbsent(moduleName, key -> new ArrayList<>())
                    .add(action);
        }

        return normalizePermissionsMap(permissionsByModule);
    }

    private Map<String, List<String>> normalizePermissionsMap(Map<String, List<String>> permissionsByModule) {
        Map<String, List<String>> normalized = new LinkedHashMap<>();

        permissionsByModule.forEach((module, actions) -> {
            List<String> cleanActions = actions.stream()
                    .filter(Objects::nonNull)
                    .distinct()
                    .sorted()
                    .toList();

            normalized.put(module, cleanActions);
        });

        return normalized;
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