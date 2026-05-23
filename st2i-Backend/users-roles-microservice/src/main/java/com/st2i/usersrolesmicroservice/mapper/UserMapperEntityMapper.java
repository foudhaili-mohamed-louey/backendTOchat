package com.st2i.usersrolesmicroservice.mapper;

import com.st2i.usersrolesmicroservice.DTO.departmentDTO.DepartmentResponseDTO;
import com.st2i.usersrolesmicroservice.DTO.userDTO.UserMapperResponseDTO;
import com.st2i.usersrolesmicroservice.entity.RoleMetadata;
import com.st2i.usersrolesmicroservice.entity.UserMapperEntity;
import com.st2i.usersrolesmicroservice.feign.DepartmentClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class UserMapperEntityMapper {

    private final DepartmentClient departmentClient;

    public UserMapperEntity toEntity(UserRepresentation kcUser, String keycloakId, RoleMetadata roleMetadata, Long departmentId) {
        Map<String, List<String>> attr = kcUser.getAttributes();

        return UserMapperEntity.builder()
                .keycloakId(keycloakId)
                .username(kcUser.getUsername())
                .firstName(kcUser.getFirstName())
                .lastName(kcUser.getLastName())
                .email(kcUser.getEmail())
                .emailVerified(kcUser.isEmailVerified() != null && kcUser.isEmailVerified())
                .isActive(kcUser.isEnabled() != null && kcUser.isEnabled())
                .cin(getAttr(attr, "cin"))
                .phone(getAttr(attr, "phone"))
                .photoUrl(getAttr(attr, "photoUrl"))
                .sex(getAttr(attr, "sex"))
                .hireDate(parseDate(getAttr(attr, "hireDate")))
                .profession(getAttr(attr, "profession"))
                .roleMetadata(roleMetadata)
                .departmentId(departmentId)
                .build();
    }

    public void updateEntity(UserMapperEntity entity, UserRepresentation kcUser, RoleMetadata roleMetadata, Long departmentId) {
        Map<String, List<String>> attr = kcUser.getAttributes();

        entity.setFirstName(kcUser.getFirstName());
        entity.setLastName(kcUser.getLastName());
        entity.setEmail(kcUser.getEmail());
        entity.setIsActive(kcUser.isEnabled() != null && kcUser.isEnabled());
        entity.setEmailVerified(kcUser.isEmailVerified() != null && kcUser.isEmailVerified());
        entity.setPhone(getAttr(attr, "phone"));
        entity.setPhotoUrl(getAttr(attr, "photoUrl"));
        entity.setSex(getAttr(attr, "sex"));
        entity.setHireDate(parseDate(getAttr(attr, "hireDate")));
        entity.setProfession(getAttr(attr, "profession"));
        entity.setRoleMetadata(roleMetadata);
        entity.setDepartmentId(departmentId);
    }

    // existing full mapper for single-user endpoints
    public UserMapperResponseDTO toResponseDTO(UserMapperEntity entity) {
        if (entity == null) return null;

        RoleMetadata role = entity.getRoleMetadata();

        String deptName = null;
        String deptCode = null;
        String deptType = null;

        if (entity.getDepartmentId() != null) {
            try {
                DepartmentResponseDTO dept = departmentClient.getDepartmentById(entity.getDepartmentId());
                deptName = dept.getName();
                deptCode = dept.getCode();
                deptType = dept.getType();
            } catch (Exception e) {
                log.warn("UserMapperEntityMapper: Could not fetch department for id {}: {}", entity.getDepartmentId(), e.getMessage());
            }
        }

        return UserMapperResponseDTO.builder()
                .id(entity.getId())
                .keycloakId(entity.getKeycloakId())
                .username(entity.getUsername())
                .firstName(entity.getFirstName())
                .lastName(entity.getLastName())
                .email(entity.getEmail())
                .photoUrl(entity.getPhotoUrl())
                .profession(entity.getProfession())
                .phone(entity.getPhone())
                .sex(entity.getSex())
                .emailVerified(entity.getEmailVerified())
                .hireDate(entity.getHireDate())
                .isActive(entity.getIsActive())
                .roleMetadataId(role != null ? role.getId() : null)
                .roleName(role != null ? role.getName() : null)
                .roleLevel(role != null ? role.getLevel() : null)
                .departmentId(entity.getDepartmentId())
                .departmentName(deptName)
                .departmentCode(deptCode)
                .departmentType(deptType)
                .build();
    }

    // NEW: batch-enriched mapper, no Feign call inside loop
    public UserMapperResponseDTO toResponseDTO(UserMapperEntity entity, DepartmentResponseDTO dept) {
        if (entity == null) return null;

        RoleMetadata role = entity.getRoleMetadata();

        return UserMapperResponseDTO.builder()
                .id(entity.getId())
                .keycloakId(entity.getKeycloakId())
                .username(entity.getUsername())
                .firstName(entity.getFirstName())
                .lastName(entity.getLastName())
                .email(entity.getEmail())
                .photoUrl(entity.getPhotoUrl())
                .profession(entity.getProfession())
                .phone(entity.getPhone())
                .sex(entity.getSex())
                .emailVerified(entity.getEmailVerified())
                .hireDate(entity.getHireDate())
                .isActive(entity.getIsActive())
                .roleMetadataId(role != null ? role.getId() : null)
                .roleName(role != null ? role.getName() : null)
                .roleLevel(role != null ? role.getLevel() : null)
                .departmentId(entity.getDepartmentId())
                .departmentName(dept != null ? dept.getName() : null)
                .departmentCode(dept != null ? dept.getCode() : null)
                .departmentType(dept != null ? dept.getType() : null)
                .build();
    }

    public UserMapperResponseDTO toResponseDTOLight(UserMapperEntity entity) {
        if (entity == null) return null;

        RoleMetadata role = entity.getRoleMetadata();

        return UserMapperResponseDTO.builder()
                .id(entity.getId())
                .keycloakId(entity.getKeycloakId())
                .username(entity.getUsername())
                .firstName(entity.getFirstName())
                .lastName(entity.getLastName())
                .email(entity.getEmail())
                .photoUrl(entity.getPhotoUrl())
                .profession(entity.getProfession())
                .phone(entity.getPhone())
                .emailVerified(entity.getEmailVerified())
                .sex(entity.getSex())
                .hireDate(entity.getHireDate())
                .isActive(entity.getIsActive())
                .roleMetadataId(role != null ? role.getId() : null)
                .roleName(role != null ? role.getName() : null)
                .roleLevel(role != null ? role.getLevel() : null)
                .departmentId(entity.getDepartmentId())
                .departmentName(null)
                .departmentCode(null)
                .departmentType(null)
                .build();
    }

    private String getAttr(Map<String, List<String>> attr, String key) {
        if (attr == null || attr.get(key) == null) return null;
        return attr.get(key).get(0);
    }

    private LocalDate parseDate(String date) {
        return date != null && !date.isBlank() ? LocalDate.parse(date) : null;
    }
}