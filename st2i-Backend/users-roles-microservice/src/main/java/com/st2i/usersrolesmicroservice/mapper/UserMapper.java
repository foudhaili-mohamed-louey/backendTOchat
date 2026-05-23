package com.st2i.usersrolesmicroservice.mapper;

import com.st2i.usersrolesmicroservice.DTO.departmentDTO.DepartmentResponseDTO;
import com.st2i.usersrolesmicroservice.DTO.userDTO.UserResponseDTO;
import com.st2i.usersrolesmicroservice.entity.RoleMetadata;
import lombok.experimental.UtilityClass;
import org.keycloak.representations.idm.UserRepresentation;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;

@UtilityClass
public class UserMapper {

    // ================================================================
    // Keycloak UserRepresentation + RoleMetadata → UserResponseDTO
    // used for all responses — has full role info for frontend
    // ================================================================
    public UserResponseDTO toDTO(UserRepresentation user, RoleMetadata roleMetadata) {

        Map<String, List<String>> attr = user.getAttributes();

        return UserResponseDTO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .isActive(user.isEnabled())
                .emailVerified(user.isEmailVerified())
                .createdAt(
                        user.getCreatedTimestamp() != null
                                ? LocalDateTime.ofEpochSecond(
                                user.getCreatedTimestamp() / 1000,
                                0,
                                ZoneOffset.UTC)
                                : null
                )
                // ===== CUSTOM ATTRIBUTES =====
                .cin(getAttr(attr, "cin"))
                .phone(getAttr(attr, "phone"))
                .photoUrl(getAttr(attr, "photoUrl"))
                .sex(getAttr(attr, "sex"))
                .hireDate(parseDate(getAttr(attr, "hireDate")))
                .profession(getAttr(attr, "profession"))
                // ===== ROLE INFO from RoleMetadata =====
                // roleMetadata can be null if role not yet synced in PostgreSQL
                .roleMetadataId(roleMetadata != null ? roleMetadata.getId() : null)
                .roleName(roleMetadata != null ? roleMetadata.getName() : null)
                .roleLevel(roleMetadata != null ? roleMetadata.getLevel() : null)
                .isSystemRole(roleMetadata != null ? roleMetadata.getIsSystemRole() : null)
                // department fields left null here — filled by overload below
                .departmentId(null)
                .departmentName(null)
                .departmentCode(null)
                .build();
    }

    // ================================================================
    // Overload — with department info
    // used in getUserById and createUser — where department is fetched
    // via Feign from department-microservice
    // ================================================================
    // In UserMapper.java — update the overload signature and field mapping
    public UserResponseDTO toDTO(UserRepresentation user,
                                 RoleMetadata roleMetadata,
                                 DepartmentResponseDTO department) {

        UserResponseDTO dto = toDTO(user, roleMetadata);

        if (department != null) {
            dto.setDepartmentId(department.getId());
            dto.setDepartmentName(department.getName());
            dto.setDepartmentCode(department.getCode());
        }

        return dto;
    }

    // ================================================================
    // Overload — when RoleMetadata is not available
    // used in edge cases where role lookup fails gracefully
    // ================================================================
    public UserResponseDTO toDTO(UserRepresentation user) {
        return toDTO(user, null);
    }

    // ================================================================
    // HELPERS
    // ================================================================
    private String getAttr(Map<String, List<String>> attr, String key) {
        if (attr == null || attr.get(key) == null) return null;
        return attr.get(key).get(0);
    }

    private LocalDate parseDate(String date) {
        return date != null && !date.isBlank() ? LocalDate.parse(date) : null;
    }
}