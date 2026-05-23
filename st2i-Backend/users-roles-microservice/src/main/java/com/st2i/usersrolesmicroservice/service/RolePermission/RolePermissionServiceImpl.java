package com.st2i.usersrolesmicroservice.service.RolePermission;

import com.st2i.usersrolesmicroservice.DTO.rolePermissionDTO.RolePermissionRequestDTO;
import com.st2i.usersrolesmicroservice.DTO.rolePermissionDTO.RolePermissionResponseDTO;
import com.st2i.usersrolesmicroservice.entity.Permission;
import com.st2i.usersrolesmicroservice.entity.PermissionAction;
import com.st2i.usersrolesmicroservice.entity.RoleMetadata;
import com.st2i.usersrolesmicroservice.entity.RolePermission;
import com.st2i.usersrolesmicroservice.mapper.RolePermissionMapper;
import com.st2i.usersrolesmicroservice.repository.PermissionRepository;
import com.st2i.usersrolesmicroservice.repository.RoleMetadataRepository;
import com.st2i.usersrolesmicroservice.repository.RolePermissionRepository;
import com.st2i.usersrolesmicroservice.security.JwtUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class RolePermissionServiceImpl implements RolePermissionService {

    private final RolePermissionRepository rolePermissionRepository;
    private final PermissionRepository permissionRepository;
    private final RoleMetadataRepository roleMetadataRepository;
    private final RolePermissionMapper rolePermissionMapper;

    private RoleMetadata getCurrentUserRole() {
        String roleName = JwtUtils.getPrimaryRole();

        if (roleName == null) {
            throw new RuntimeException("Cannot determine current user role from token");
        }

        return roleMetadataRepository.findByName(roleName)
                .orElseThrow(() -> new RuntimeException(
                        "Role metadata not found for current user: " + roleName));
    }

    private void validateCanManageRolePermissions(
            RoleMetadata targetRole,
            RoleMetadata currentUserRole
    ) {
        if (targetRole.getIsSystemRole()) {
            throw new IllegalArgumentException(
                    "Cannot modify permissions of system role: " + targetRole.getName());
        }

        if (targetRole.getLevel() >= currentUserRole.getLevel()) {
            throw new IllegalArgumentException(
                    "Cannot modify permissions of a role with level >= your own level");
        }

        if (targetRole.getName().equals(currentUserRole.getName())) {
            throw new IllegalArgumentException(
                    "Cannot modify permissions of your own role");
        }
    }

    private List<Long> normalizePermissionIds(List<Long> requestedPermissionIds) {
        if (requestedPermissionIds == null || requestedPermissionIds.isEmpty()) {
            return new ArrayList<>();
        }

        List<Permission> requestedPermissions = permissionRepository.findAllById(requestedPermissionIds);

        if (requestedPermissions.size() != new HashSet<>(requestedPermissionIds).size()) {
            throw new RuntimeException("One or more permissions were not found");
        }

        Set<Long> normalizedIds = requestedPermissions.stream()
                .map(Permission::getId)
                .collect(Collectors.toSet());

        Map<Long, List<Permission>> permissionsByModuleId = requestedPermissions.stream()
                .collect(Collectors.groupingBy(permission -> permission.getModule().getId()));

        for (Map.Entry<Long, List<Permission>> entry : permissionsByModuleId.entrySet()) {
            boolean hasWritePermission = entry.getValue().stream()
                    .anyMatch(permission ->
                            permission.getAction().name().equals("CREATE") ||
                                    permission.getAction().name().equals("UPDATE") ||
                                    permission.getAction().name().equals("DELETE")
                    );

            boolean hasReadPermission = entry.getValue().stream()
                    .anyMatch(permission -> permission.getAction().name().equals("READ"));

            if (hasWritePermission && !hasReadPermission) {
                Permission readPermission = permissionRepository
                        .findByModuleIdAndAction(entry.getKey(), PermissionAction.READ)
                        .orElseThrow(() -> new RuntimeException(
                                "READ permission not found for module id: " + entry.getKey()));

                normalizedIds.add(readPermission.getId());
            }
        }

        return new ArrayList<>(normalizedIds);
    }

    @Override
    public RolePermissionResponseDTO assignPermissionsToRole(RolePermissionRequestDTO requestDTO) {

        RoleMetadata currentUserRole = getCurrentUserRole();

        RoleMetadata targetRole = roleMetadataRepository
                .findById(requestDTO.getRoleMetadataId())
                .orElseThrow(() -> new RuntimeException(
                        "Role not found: " + requestDTO.getRoleMetadataId()));

        validateCanManageRolePermissions(targetRole, currentUserRole);

        List<Long> requestedPermissionIds = normalizePermissionIds(requestDTO.getPermissionIds());

        List<RolePermission> existingRolePermissions = rolePermissionRepository
                .findByRoleMetadataId(targetRole.getId());

        Set<Long> existingPermissionIds = existingRolePermissions.stream()
                .map(rp -> rp.getPermission().getId())
                .collect(Collectors.toSet());

        List<RolePermission> savedRolePermissions = new ArrayList<>();

        for (RolePermission rp : existingRolePermissions) {
            if (!requestedPermissionIds.contains(rp.getPermission().getId())) {
                rolePermissionRepository.delete(rp);
            } else {
                savedRolePermissions.add(rp);
            }
        }

        for (Long permissionId : requestedPermissionIds) {
            if (!existingPermissionIds.contains(permissionId)) {
                Permission permission = permissionRepository.findById(permissionId)
                        .orElseThrow(() -> new RuntimeException(
                                "Permission not found: " + permissionId));

                RolePermission rp = RolePermission.builder()
                        .roleMetadata(targetRole)
                        .permission(permission)
                        .build();

                savedRolePermissions.add(rolePermissionRepository.save(rp));
            }
        }

        return rolePermissionMapper.toResponseDTO(savedRolePermissions);
    }

    @Override
    @Transactional(readOnly = true)
    public RolePermissionResponseDTO getPermissionsByRole(Long roleMetadataId) {
        List<RolePermission> rolePermissions = rolePermissionRepository
                .findByRoleMetadataId(roleMetadataId);

        return rolePermissionMapper.toResponseDTO(rolePermissions);
    }

    @Override
    public void deletePermissionsByRole(Long roleMetadataId) {

        RoleMetadata currentUserRole = getCurrentUserRole();

        RoleMetadata targetRole = roleMetadataRepository
                .findById(roleMetadataId)
                .orElseThrow(() -> new RuntimeException(
                        "Role not found: " + roleMetadataId));

        validateCanManageRolePermissions(targetRole, currentUserRole);

        rolePermissionRepository.deleteByRoleMetadataId(roleMetadataId);
    }

    @Override
    public void removePermissionFromRole(Long roleMetadataId, Long permissionId) {

        RoleMetadata currentUserRole = getCurrentUserRole();

        RoleMetadata targetRole = roleMetadataRepository
                .findById(roleMetadataId)
                .orElseThrow(() -> new RuntimeException(
                        "Role not found: " + roleMetadataId));

        validateCanManageRolePermissions(targetRole, currentUserRole);

        rolePermissionRepository
                .findByRoleMetadataIdAndPermissionId(roleMetadataId, permissionId)
                .ifPresent(rolePermissionRepository::delete);
    }
}