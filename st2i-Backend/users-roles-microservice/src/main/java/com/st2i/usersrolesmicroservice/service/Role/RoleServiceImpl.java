package com.st2i.usersrolesmicroservice.service.Role;

import com.st2i.usersrolesmicroservice.DTO.roleDTO.RoleRequestDTO;
import com.st2i.usersrolesmicroservice.DTO.roleDTO.RoleResponseDTO;
import com.st2i.usersrolesmicroservice.DTO.roleDTO.RoleSearchCriteria;
import com.st2i.usersrolesmicroservice.entity.RoleMetadata;
import com.st2i.usersrolesmicroservice.mapper.RoleMapper;
import com.st2i.usersrolesmicroservice.repository.RoleMetadataRepository;
import com.st2i.usersrolesmicroservice.repository.UserMapperRepository;
import com.st2i.usersrolesmicroservice.security.JwtUtils;
import com.st2i.usersrolesmicroservice.specification.RoleMetadataSpecification;
import lombok.RequiredArgsConstructor;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.resource.RoleResource;
import org.keycloak.representations.idm.RoleRepresentation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RoleServiceImpl implements RoleService {

    private final Keycloak keycloak;
    private final RoleMapper roleMapper;
    private final RoleMetadataRepository roleMetadataRepository;
    private final UserMapperRepository userMapperRepository;

    private static final String REALM = "pfe-realm";
    private static final String SUPER_ADMIN = "SUPER_ADMIN";
    private static final String ADMIN = "ADMIN";

    // ================================================================
    // HELPER — get current user's RoleMetadata from JWT
    // ================================================================
    private RoleMetadata getCurrentUserRole() {
        String roleName = JwtUtils.getPrimaryRole();
        if (roleName == null)
            throw new RuntimeException("Cannot determine current user role from token");

        return roleMetadataRepository.findByName(roleName)
                .orElseThrow(() -> new RuntimeException(
                        "Role metadata not found for current user: " + roleName));
    }

    // ================================================================
    // CREATE ROLE
    // Rules:
    // 1. Name cannot be SUPER_ADMIN or ADMIN
    // 2. Name must be unique
    // 3. newRole.level < currentUser.level
    // 4. isSystemRole always false — cannot be set from API
    // ================================================================
    @Override
    @Transactional
    public RoleResponseDTO createRole(RoleRequestDTO dto) {

        RoleMetadata currentUserRole = getCurrentUserRole();

        if (dto.getName().equalsIgnoreCase(SUPER_ADMIN) ||
                dto.getName().equalsIgnoreCase(ADMIN)) {
            throw new IllegalArgumentException(
                    "Cannot create a role with reserved name: " + dto.getName());
        }

        if (roleMetadataRepository.existsByName(dto.getName())) {
            throw new IllegalArgumentException(
                    "Role name already exists: " + dto.getName());
        }

        if (dto.getLevel() >= currentUserRole.getLevel()) {
            throw new IllegalArgumentException(
                    "Cannot create a role with level >= your own level ("
                            + currentUserRole.getLevel() + ")");
        }

        RoleRepresentation role = new RoleRepresentation();
        role.setName(dto.getName());

        try {
            keycloak.realm(REALM).roles().create(role);
        } catch (Exception e) {
            throw new RuntimeException(
                    "Failed to create role in Keycloak: " + e.getMessage());
        }

        RoleRepresentation createdRole = keycloak.realm(REALM)
                .roles().get(dto.getName()).toRepresentation();

        if (roleMetadataRepository.existsByKeycloakRoleId(createdRole.getId())) {
            throw new IllegalArgumentException(
                    "Role already linked: " + createdRole.getId());
        }

        RoleMetadata roleMetadata = roleMapper.toEntity(dto, createdRole.getId());
        RoleMetadata saved = roleMetadataRepository.save(roleMetadata);

        return roleMapper.toDTO(saved);
    }

    // ================================================================
    // DELETE ROLE
    // Rules:
    // 1. Cannot delete system roles
    // 2. Cannot delete equal or higher roles
    // 3. Cannot delete your own role
    // 4. Cannot delete role assigned to users
    // ================================================================
    @Override
    @Transactional
    public void deleteRole(String name) {

        RoleMetadata currentUserRole = getCurrentUserRole();

        RoleMetadata targetRole = roleMetadataRepository.findByName(name)
                .orElseThrow(() -> new RuntimeException("Role not found: " + name));

        if (targetRole.getIsSystemRole()) {
            throw new IllegalArgumentException(
                    "Cannot delete system role: " + name);
        }

        if (targetRole.getLevel() >= currentUserRole.getLevel()) {
            throw new IllegalArgumentException(
                    "Cannot delete a role with level >= your own level");
        }

        if (targetRole.getName().equals(currentUserRole.getName())) {
            throw new IllegalArgumentException("Cannot delete your own role");
        }

        if (userMapperRepository.existsByRoleMetadataId(targetRole.getId())) {
            throw new IllegalArgumentException(
                    "Cannot delete role — users are still assigned to it. Reassign users first.");
        }

        keycloak.realm(REALM).roles().deleteRole(name);
        roleMetadataRepository.delete(targetRole);
    }

    // ================================================================
    // UPDATE ROLE
    // Rules:
    // 1. Cannot modify system roles
    // 2. Cannot modify your own role
    // 3. Cannot modify equal or higher roles
    // 4. Cannot rename to SUPER_ADMIN or ADMIN
    // 5. Name must be unique
    // 6. newLevel < currentUser.level
    // ================================================================
    @Override
    @Transactional
    public RoleResponseDTO updateRole(String name, RoleRequestDTO dto) {

        RoleMetadata currentUserRole = getCurrentUserRole();

        RoleMetadata targetRole = roleMetadataRepository.findByName(name)
                .orElseThrow(() -> new RuntimeException("Role not found: " + name));

        if (targetRole.getIsSystemRole()) {
            throw new IllegalArgumentException(
                    "Cannot modify system role: " + name);
        }

        if (targetRole.getName().equals(currentUserRole.getName())) {
            throw new IllegalArgumentException("Cannot modify your own role");
        }

        if (targetRole.getLevel() >= currentUserRole.getLevel()) {
            throw new IllegalArgumentException(
                    "Cannot modify a role with level >= your own level");
        }

        if (!name.equals(dto.getName()) &&
                (dto.getName().equalsIgnoreCase(SUPER_ADMIN) ||
                        dto.getName().equalsIgnoreCase(ADMIN))) {
            throw new IllegalArgumentException(
                    "Cannot rename role to reserved name: " + dto.getName());
        }

        if (!name.equals(dto.getName()) &&
                roleMetadataRepository.existsByName(dto.getName())) {
            throw new IllegalArgumentException(
                    "Role name already exists: " + dto.getName());
        }

        if (dto.getLevel() >= currentUserRole.getLevel()) {
            throw new IllegalArgumentException(
                    "Cannot set level >= your own level ("
                            + currentUserRole.getLevel() + ")");
        }

        if (!name.equals(dto.getName())) {
            RoleResource roleResource = keycloak.realm(REALM).roles().get(name);
            RoleRepresentation roleRepresentation = roleResource.toRepresentation();
            roleRepresentation.setName(dto.getName());
            roleResource.update(roleRepresentation);
        }

        roleMapper.updateEntity(dto, targetRole);
        RoleMetadata updated = roleMetadataRepository.save(targetRole);

        return roleMapper.toDTO(updated);
    }

    // ================================================================
    // GET ALL ROLES
    // ================================================================
    @Override
    public List<RoleResponseDTO> getRoles() {
        return roleMetadataRepository.findAll()
                .stream()
                .map(roleMapper::toDTO)
                .collect(Collectors.toList());
    }

    // ================================================================
    // GET BY NAME
    // ================================================================
    @Override
    public RoleResponseDTO getRoleByName(String name) {
        return roleMapper.toDTO(
                roleMetadataRepository.findByName(name)
                        .orElseThrow(() -> new RuntimeException(
                                "Role not found: " + name)));
    }

    // ================================================================
    // GET MANAGEABLE ROLES
    // returns only roles with level strictly less than current user's level
    // ================================================================
    @Override
    public List<RoleResponseDTO> getManageableRoles() {
        RoleMetadata currentUserRole = getCurrentUserRole();
        return roleMetadataRepository
                .findByLevelLessThan(currentUserRole.getLevel())
                .stream()
                .map(roleMapper::toDTO)
                .collect(Collectors.toList());
    }

    // ================================================================
    // SEARCH ROLES WITH FILTERS + PAGINATION
    // ================================================================
    @Override
    public Page<RoleResponseDTO> searchRoles(RoleSearchCriteria criteria, Pageable pageable) {
        return roleMetadataRepository
                .findAll(RoleMetadataSpecification.withFilters(criteria), pageable)
                .map(roleMapper::toDTO);
    }
}