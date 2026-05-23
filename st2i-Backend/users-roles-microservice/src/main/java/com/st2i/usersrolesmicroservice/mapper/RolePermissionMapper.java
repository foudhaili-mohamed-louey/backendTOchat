package com.st2i.usersrolesmicroservice.mapper;

import com.st2i.usersrolesmicroservice.DTO.permissionDTO.PermissionResponseDTO;
import com.st2i.usersrolesmicroservice.DTO.rolePermissionDTO.RolePermissionResponseDTO;
import com.st2i.usersrolesmicroservice.entity.RolePermission;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class RolePermissionMapper {

    public RolePermissionResponseDTO toResponseDTO(List<RolePermission> rolePermissions) {

        if (rolePermissions == null || rolePermissions.isEmpty()) {
            return null;
        }

        RolePermission first = rolePermissions.get(0);

        List<PermissionResponseDTO> permissionDTOList = rolePermissions.stream()
                .map(rp -> PermissionResponseDTO.builder()
                        .id(rp.getPermission().getId())
                        .action(rp.getPermission().getAction())
                        .moduleId(rp.getPermission().getModule().getId())
                        .moduleName(rp.getPermission().getModule().getName())
                        .build())
                .collect(Collectors.toList());

        return RolePermissionResponseDTO.builder()
                .roleMetadataId(first.getRoleMetadata().getId())
                .roleName(first.getRoleMetadata().getName())
                .roleLevel(first.getRoleMetadata().getLevel())
                .permissions(permissionDTOList)
                .build();
    }
}