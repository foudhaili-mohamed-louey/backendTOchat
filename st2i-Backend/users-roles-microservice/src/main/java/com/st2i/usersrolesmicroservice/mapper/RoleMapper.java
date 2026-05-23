package com.st2i.usersrolesmicroservice.mapper;

import com.st2i.usersrolesmicroservice.DTO.roleDTO.RoleRequestDTO;
import com.st2i.usersrolesmicroservice.DTO.roleDTO.RoleResponseDTO;
import com.st2i.usersrolesmicroservice.entity.RoleMetadata;
import org.keycloak.representations.idm.RoleRepresentation;
import org.springframework.stereotype.Component;

@Component
public class RoleMapper {

    // Keycloak RoleRepresentation → RoleResponseDTO
    // used when fetching roles directly from Keycloak (no metadata yet)
    public RoleResponseDTO toDTO(RoleRepresentation role) {
        if (role == null) return null;

        return RoleResponseDTO.builder()
                .keycloakRoleId(role.getId())
                .name(role.getName())
                .build();
    }

    // RoleMetadata (PostgreSQL) → RoleResponseDTO
    // used when fetching roles with full metadata (level, description, timestamps)
    public RoleResponseDTO toDTO(RoleMetadata roleMetadata) {
        if (roleMetadata == null) return null;

        return RoleResponseDTO.builder()
                .id(roleMetadata.getId())
                .keycloakRoleId(roleMetadata.getKeycloakRoleId())
                .name(roleMetadata.getName())
                .level(roleMetadata.getLevel())
                .description(roleMetadata.getDescription())
                .isSystemRole(roleMetadata.getIsSystemRole())
                .createdAt(roleMetadata.getCreatedAt())
                .updatedAt(roleMetadata.getUpdatedAt())
                .build();
    }

    // RoleRequestDTO → RoleMetadata (PostgreSQL)
    // used on CREATE — keycloakRoleId comes from Keycloak, passed separately
    // isSystemRole always false on create — system roles are seeded only
    public RoleMetadata toEntity(RoleRequestDTO dto, String keycloakRoleId) {
        if (dto == null) return null;

        return RoleMetadata.builder()
                .keycloakRoleId(keycloakRoleId)
                .name(dto.getName())
                .level(dto.getLevel())
                .description(dto.getDescription())
                .isSystemRole(false)
                .build();
    }

    // RoleRequestDTO → existing RoleMetadata
    // used on UPDATE — only updates name, level, description
    // never touches IDs or isSystemRole
    public void updateEntity(RoleRequestDTO dto, RoleMetadata existingRole) {
        if (dto == null || existingRole == null) return;

        existingRole.setName(dto.getName());
        existingRole.setLevel(dto.getLevel());
        existingRole.setDescription(dto.getDescription());
        // isSystemRole never updated here — system roles are immutable
    }
}