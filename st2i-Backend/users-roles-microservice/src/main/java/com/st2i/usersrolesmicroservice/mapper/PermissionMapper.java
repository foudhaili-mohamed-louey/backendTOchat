package com.st2i.usersrolesmicroservice.mapper;

import com.st2i.usersrolesmicroservice.DTO.permissionDTO.PermissionRequestDTO;
import com.st2i.usersrolesmicroservice.DTO.permissionDTO.PermissionResponseDTO;
import com.st2i.usersrolesmicroservice.entity.Module;
import com.st2i.usersrolesmicroservice.entity.Permission;

public class PermissionMapper {

    public static Permission toEntity(PermissionRequestDTO dto, Module module) {
        Permission permission = new Permission();
        permission.setAction(dto.getAction());
        permission.setModule(module);
        return permission;
    }

    public static PermissionResponseDTO toResponseDTO(Permission permission) {
        PermissionResponseDTO dto = new PermissionResponseDTO();
        dto.setId(permission.getId());
        dto.setAction(permission.getAction());
        dto.setModuleId(permission.getModule().getId());
        dto.setModuleName(permission.getModule().getName());
        return dto;
    }
}