package com.st2i.usersrolesmicroservice.service.RolePermission;

import com.st2i.usersrolesmicroservice.DTO.rolePermissionDTO.RolePermissionRequestDTO;
import com.st2i.usersrolesmicroservice.DTO.rolePermissionDTO.RolePermissionResponseDTO;

public interface RolePermissionService {

    // assign/sync permissions to a role
    RolePermissionResponseDTO assignPermissionsToRole(RolePermissionRequestDTO requestDTO);

    // fetch all permissions of a role
    RolePermissionResponseDTO getPermissionsByRole(Long roleMetadataId);

    // delete all permissions of a role
    void deletePermissionsByRole(Long roleMetadataId);

    // remove one specific permission from a role
    void removePermissionFromRole(Long roleMetadataId, Long permissionId);
}