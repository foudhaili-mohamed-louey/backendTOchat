package com.st2i.usersrolesmicroservice.service.Permission;

import com.st2i.usersrolesmicroservice.DTO.permissionDTO.PermissionResponseDTO;
import com.st2i.usersrolesmicroservice.entity.Module;
import com.st2i.usersrolesmicroservice.entity.PermissionAction;

import java.util.List;

public interface PermissionService {

    PermissionResponseDTO createPermission(PermissionAction action, Long moduleId);

    void deletePermission(Long id);

    PermissionResponseDTO updatePermission(Long id, PermissionAction newAction, Long moduleId);

    List<PermissionResponseDTO> getAllPermissions();

    List<PermissionResponseDTO> getPermissionsByModule(Long moduleId);

    void createStandardPermissionsForModule(Module module);
}