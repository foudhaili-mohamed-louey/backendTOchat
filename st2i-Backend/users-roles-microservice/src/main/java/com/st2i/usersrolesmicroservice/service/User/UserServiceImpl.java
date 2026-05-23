package com.st2i.usersrolesmicroservice.service.User;

import com.st2i.usersrolesmicroservice.DTO.departmentDTO.DepartmentResponseDTO;
import com.st2i.usersrolesmicroservice.DTO.userDTO.*;
import com.st2i.usersrolesmicroservice.entity.RoleMetadata;
import com.st2i.usersrolesmicroservice.entity.UserMapperEntity;
import com.st2i.usersrolesmicroservice.feign.DepartmentClient;
import com.st2i.usersrolesmicroservice.mapper.UserMapperEntityMapper;
import com.st2i.usersrolesmicroservice.repository.RoleMetadataRepository;
import com.st2i.usersrolesmicroservice.repository.UserMapperRepository;
import com.st2i.usersrolesmicroservice.security.JwtUtils;
import com.st2i.usersrolesmicroservice.specification.UserMapperSpecification;
import jakarta.ws.rs.core.Response;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.RoleRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final Keycloak keycloak;
    private final RoleMetadataRepository roleMetadataRepository;
    private final UserMapperRepository userMapperRepository;
    private final UserMapperEntityMapper userMapperEntityMapper;
    private final DepartmentClient departmentClient;

    private static final String REALM = "pfe-realm";
    private static final String SUPER_ADMIN = "SUPER_ADMIN";
    private static final Set<String> FREE_ROLES = Set.of("ADMIN", "SUPER_ADMIN");

    // ================================================================
    // PRIVATE HELPERS
    // ================================================================

    private RoleMetadata getCurrentUserRole() {
        String roleName = JwtUtils.getPrimaryRole();
        if (roleName == null)
            throw new RuntimeException("Cannot determine current user role from token");

        return roleMetadataRepository.findByName(roleName)
                .orElseThrow(() -> new RuntimeException(
                        "Role metadata not found for current user: " + roleName));
    }

    private String getUserRealmRoleName(String userId) {
        return keycloak.realm(REALM).users().get(userId)
                .roles().realmLevel().listAll().stream()
                .filter(r -> !r.getName().startsWith("default-roles")
                        && !r.getName().equals("offline_access")
                        && !r.getName().equals("uma_authorization"))
                .findFirst()
                .map(RoleRepresentation::getName)
                .orElse(null);
    }

    private RoleMetadata getUserRoleMetadata(String userId) {
        String roleName = getUserRealmRoleName(userId);
        if (roleName == null) return null;
        return roleMetadataRepository.findByName(roleName).orElse(null);
    }

    private void setPassword(String userId, String password) {
        CredentialRepresentation credential = new CredentialRepresentation();
        credential.setType(CredentialRepresentation.PASSWORD);
        credential.setTemporary(false);
        credential.setValue(password);
        keycloak.realm(REALM).users().get(userId).resetPassword(credential);
    }

    private String extractUserId(Response response) {
        if (response.getLocation() == null)
            throw new RuntimeException("User creation failed: Location header is null");
        return response.getLocation().getPath().replaceAll(".*/([^/]+)$", "$1");
    }

    private Map<String, List<String>> buildAttributes(
            Map<String, List<String>> existing,
            String phone,
            String photoUrl,
            String sex,
            String hireDate,
            String profession
    ) {
        Map<String, List<String>> attributes =
                existing != null ? new HashMap<>(existing) : new HashMap<>();

        attributes.put("phone", List.of(phone));
        attributes.put("photoUrl", List.of(Optional.ofNullable(photoUrl).orElse("")));
        attributes.put("sex", List.of(sex));
        attributes.put("hireDate", List.of(hireDate));
        attributes.put("profession", List.of(profession));

        return attributes;
    }

    private void syncToUserMapper(
            String keycloakId,
            UserRepresentation kcUser,
            RoleMetadata roleMetadata,
            Long departmentId
    ) {
        Optional<UserMapperEntity> existing = userMapperRepository.findByKeycloakId(keycloakId);

        if (existing.isPresent()) {
            UserMapperEntity entity = existing.get();
            userMapperEntityMapper.updateEntity(entity, kcUser, roleMetadata, departmentId);
            userMapperRepository.save(entity);
        } else {
            UserMapperEntity entity = userMapperEntityMapper.toEntity(
                    kcUser, keycloakId, roleMetadata, departmentId
            );
            userMapperRepository.save(entity);
        }
    }

    private UserMapperResponseDTO readFromMapper(String keycloakId) {
        return userMapperRepository.findByKeycloakId(keycloakId)
                .map(userMapperEntityMapper::toResponseDTO)
                .orElseThrow(() -> new RuntimeException(
                        "UserMapper not found after sync for keycloakId: " + keycloakId));
    }

    // ================================================================
    // EMAIL VERIFIED — on-demand lightweight sync
    // Only calls Keycloak if local DB says emailVerified = false
    // Only updates emailVerified field, nothing else
    // Called only for currently displayed page rows or single user fetch
    // ================================================================
    private void syncEmailVerifiedIfNeeded(UserMapperEntity entity) {
        if (entity == null) return;

        // Already true locally → trust DB, skip Keycloak call completely
        if (Boolean.TRUE.equals(entity.getEmailVerified())) {
            return;
        }

        try {
            UserRepresentation kcUser = keycloak.realm(REALM)
                    .users()
                    .get(entity.getKeycloakId())
                    .toRepresentation();

            boolean keycloakVerified = Boolean.TRUE.equals(kcUser.isEmailVerified());

            if (keycloakVerified) {
                entity.setEmailVerified(true);
                userMapperRepository.save(entity);
                log.info("[EmailSync] emailVerified synced to TRUE for keycloakId={}",
                        entity.getKeycloakId());
            }
        } catch (Exception e) {
            log.warn("[EmailSync] Could not sync emailVerified for keycloakId={}: {}",
                    entity.getKeycloakId(), e.getMessage());
            // silently skip — local value stays false, no crash, no cascade failure
        }
    }

    private Map<Long, DepartmentResponseDTO> fetchDepartmentsMap(Set<Long> departmentIds) {
        if (departmentIds == null || departmentIds.isEmpty()) {
            return Collections.emptyMap();
        }

        try {
            return departmentClient.getDepartmentsByIds(new ArrayList<>(departmentIds))
                    .stream()
                    .collect(Collectors.toMap(DepartmentResponseDTO::getId, Function.identity()));
        } catch (Exception e) {
            log.warn("UserServiceImpl: Could not batch-fetch departments: {}", e.getMessage());
            return Collections.emptyMap();
        }
    }

    private Page<UserMapperResponseDTO> enrichUsersPage(Page<UserMapperEntity> page, Pageable pageable) {
        List<UserMapperEntity> entities = page.getContent();

        // ── on-demand emailVerified sync (only unverified rows on current page) ──
        entities.stream()
                .filter(entity -> !Boolean.TRUE.equals(entity.getEmailVerified()))
                .forEach(this::syncEmailVerifiedIfNeeded);

        // ── batch department enrichment (one Feign call for the whole page) ──
        Set<Long> departmentIds = entities.stream()
                .map(UserMapperEntity::getDepartmentId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        Map<Long, DepartmentResponseDTO> departmentMap = fetchDepartmentsMap(departmentIds);

        List<UserMapperResponseDTO> content = entities.stream()
                .map(entity -> userMapperEntityMapper.toResponseDTO(
                        entity,
                        departmentMap.get(entity.getDepartmentId())
                ))
                .toList();

        return new PageImpl<>(content, pageable, page.getTotalElements());
    }

    // ================================================================
    // CREATE USER
    // ================================================================
    @Override
    @Transactional
    public UserMapperResponseDTO createUser(UserCreateDTO dto) {

        RoleMetadata currentUserRole = getCurrentUserRole();

        RoleMetadata targetRole = roleMetadataRepository
                .findById(dto.getRoleMetadataId())
                .orElseThrow(() -> new RuntimeException(
                        "Role not found: " + dto.getRoleMetadataId()));

        if (targetRole.getName().equalsIgnoreCase(SUPER_ADMIN))
            throw new IllegalArgumentException("Cannot assign SUPER_ADMIN role to a user");

        if (targetRole.getLevel() >= currentUserRole.getLevel())
            throw new IllegalArgumentException("Cannot assign a role with level >= your own level");

        boolean requiresDepartment = !FREE_ROLES.contains(targetRole.getName().toUpperCase());

        if (requiresDepartment && dto.getDepartmentId() == null)
            throw new IllegalArgumentException(
                    "Department is required for role: " + targetRole.getName());

        UserRepresentation user = new UserRepresentation();
        user.setUsername(dto.getUsername());
        user.setFirstName(dto.getFirstName());
        user.setLastName(dto.getLastName());
        user.setEmail(dto.getEmail());
        user.setEnabled(dto.getIsActive());
        user.setEmailVerified(false);
        user.setRequiredActions(List.of("VERIFY_EMAIL", "UPDATE_PASSWORD"));
        user.setAttributes(buildAttributes(
                null,
                dto.getPhone(),
                dto.getPhotoUrl(),
                dto.getSex(),
                dto.getHireDate(),
                dto.getProfession()
        ));

        Map<String, List<String>> attrs = user.getAttributes();
        attrs.put("cin", List.of(dto.getCin()));
        user.setAttributes(attrs);

        Response response = keycloak.realm(REALM).users().create(user);
        if (response.getStatus() != 201)
            throw new RuntimeException(
                    "Failed to create user in Keycloak. Status: "
                            + response.getStatus() + " — " + response.readEntity(String.class)
            );

        String userId = extractUserId(response);

        RoleRepresentation role = keycloak.realm(REALM)
                .roles().get(targetRole.getName()).toRepresentation();
        keycloak.realm(REALM).users().get(userId)
                .roles().realmLevel().add(List.of(role));

        keycloak.realm(REALM).users().get(userId).sendVerifyEmail();

        UserRepresentation created = keycloak.realm(REALM).users().get(userId).toRepresentation();
        Long deptId = requiresDepartment ? dto.getDepartmentId() : null;

        syncToUserMapper(userId, created, targetRole, deptId);

        return readFromMapper(userId);
    }

    // ================================================================
    // UPDATE USER AS ADMIN
    // ================================================================
    @Override
    @Transactional
    public UserMapperResponseDTO updateUserAsAdmin(String userId, UserAdminUpdateDTO dto) {

        RoleMetadata currentUserRole = getCurrentUserRole();
        RoleMetadata targetUserRole = getUserRoleMetadata(userId);

        if (targetUserRole != null && targetUserRole.getLevel() >= currentUserRole.getLevel())
            throw new IllegalArgumentException(
                    "Cannot modify a user with equal or higher role level");

        RoleMetadata newRole = roleMetadataRepository
                .findById(dto.getRoleMetadataId())
                .orElseThrow(() -> new RuntimeException(
                        "Role not found: " + dto.getRoleMetadataId()));

        if (newRole.getName().equalsIgnoreCase(SUPER_ADMIN))
            throw new IllegalArgumentException("Cannot assign SUPER_ADMIN role to a user");

        if (newRole.getLevel() >= currentUserRole.getLevel())
            throw new IllegalArgumentException("Cannot assign a role with level >= your own level");

        UserRepresentation existingUser = keycloak.realm(REALM)
                .users().get(userId).toRepresentation();

        boolean emailChanged = existingUser.getEmail() != null
                && !existingUser.getEmail().equalsIgnoreCase(dto.getEmail());

        existingUser.setFirstName(dto.getFirstName());
        existingUser.setLastName(dto.getLastName());
        existingUser.setEmail(dto.getEmail());
        existingUser.setEnabled(dto.getIsActive());
        existingUser.setAttributes(buildAttributes(
                existingUser.getAttributes(),
                dto.getPhone(),
                dto.getPhotoUrl(),
                dto.getSex(),
                dto.getHireDate(),
                dto.getProfession()
        ));

        if (emailChanged) {
            existingUser.setEmailVerified(false);
            existingUser.setRequiredActions(List.of("VERIFY_EMAIL"));
        }

        try {
            keycloak.realm(REALM).users().get(userId).update(existingUser);
        } catch (jakarta.ws.rs.ClientErrorException e) {
            if (e.getResponse().getStatus() == 409)
                throw new IllegalArgumentException(
                        "Email already in use by another account: " + dto.getEmail());
            throw new RuntimeException("Failed to update user: " + e.getMessage());
        }

        if (emailChanged) {
            keycloak.realm(REALM).users().get(userId).sendVerifyEmail();
        }

        if (targetUserRole == null || !targetUserRole.getId().equals(newRole.getId())) {
            List<RoleRepresentation> oldRoles = keycloak.realm(REALM)
                    .users().get(userId).roles().realmLevel().listAll().stream()
                    .filter(r -> !r.getName().startsWith("default-roles")
                            && !r.getName().equals("offline_access")
                            && !r.getName().equals("uma_authorization"))
                    .collect(Collectors.toList());

            if (!oldRoles.isEmpty()) {
                keycloak.realm(REALM).users().get(userId)
                        .roles().realmLevel().remove(oldRoles);
            }

            RoleRepresentation newRoleRep = keycloak.realm(REALM)
                    .roles().get(newRole.getName()).toRepresentation();
            keycloak.realm(REALM).users().get(userId)
                    .roles().realmLevel().add(List.of(newRoleRep));
        }

        boolean requiresDepartment = !FREE_ROLES.contains(newRole.getName().toUpperCase());
        Long deptId = requiresDepartment ? dto.getDepartmentId() : null;

        UserRepresentation updated = keycloak.realm(REALM).users().get(userId).toRepresentation();
        syncToUserMapper(userId, updated, newRole, deptId);

        return readFromMapper(userId);
    }

    // ================================================================
    // DELETE USER
    // ================================================================
    @Override
    @Transactional
    public void deleteUser(String userId) {

        RoleMetadata currentUserRole = getCurrentUserRole();

        if (userId.equals(JwtUtils.getUserId()))
            throw new IllegalArgumentException("Cannot delete your own account");

        RoleMetadata targetUserRole = getUserRoleMetadata(userId);
        if (targetUserRole != null && targetUserRole.getLevel() >= currentUserRole.getLevel())
            throw new IllegalArgumentException(
                    "Cannot delete a user with equal or higher role level");

        keycloak.realm(REALM).users().get(userId).remove();

        userMapperRepository.findByKeycloakId(userId)
                .ifPresent(userMapperRepository::delete);
    }

    // ================================================================
    // UPDATE OWN PROFILE
    // ================================================================
    @Override
    @Transactional
    public UserMapperResponseDTO updateUserProfile(String userId, UserProfileUpdateDTO dto) {

        if (!userId.equals(JwtUtils.getUserId()))
            throw new IllegalArgumentException("You can only update your own profile");

        UserRepresentation user = keycloak.realm(REALM).users().get(userId).toRepresentation();

        boolean emailChanged = user.getEmail() != null
                && !user.getEmail().equalsIgnoreCase(dto.getEmail());

        user.setFirstName(dto.getFirstName());
        user.setLastName(dto.getLastName());
        user.setEmail(dto.getEmail());
        user.setAttributes(buildAttributes(
                user.getAttributes(),
                dto.getPhone(),
                dto.getPhotoUrl(),
                dto.getSex(),
                dto.getHireDate(),
                dto.getProfession()
        ));

        if (emailChanged) {
            user.setEmailVerified(false);
            user.setRequiredActions(List.of("VERIFY_EMAIL"));
        }

        try {
            keycloak.realm(REALM).users().get(userId).update(user);
        } catch (jakarta.ws.rs.ClientErrorException e) {
            if (e.getResponse().getStatus() == 409)
                throw new IllegalArgumentException(
                        "Email already in use by another account: " + dto.getEmail());
            throw new RuntimeException("Failed to update user: " + e.getMessage());
        }

        if (emailChanged) {
            keycloak.realm(REALM).users().get(userId).sendVerifyEmail();
        }

        UserMapperEntity existingMapper = userMapperRepository
                .findByKeycloakId(userId)
                .orElseThrow(() -> new RuntimeException(
                        "UserMapper not found for keycloakId: " + userId));

        RoleMetadata role = existingMapper.getRoleMetadata();
        Long deptId = existingMapper.getDepartmentId();

        UserRepresentation updated = keycloak.realm(REALM).users().get(userId).toRepresentation();
        syncToUserMapper(userId, updated, role, deptId);

        return readFromMapper(userId);
    }

    // ================================================================
    // CHANGE PASSWORD
    // ================================================================
    @Override
    public void changePassword(String userId, UserPasswordChangeDTO dto) {

        if (!userId.equals(JwtUtils.getUserId()))
            throw new IllegalArgumentException("You can only change your own password");

        if (!dto.getNewPassword().equals(dto.getConfirmPassword()))
            throw new IllegalArgumentException(
                    "New password and confirm password do not match");

        setPassword(userId, dto.getNewPassword());
    }

    // ================================================================
    // RESET PASSWORD
    // ================================================================
    @Override
    public void resetUserPassword(String userId) {

        RoleMetadata currentUserRole = getCurrentUserRole();
        RoleMetadata targetUserRole = getUserRoleMetadata(userId);

        if (targetUserRole != null && targetUserRole.getLevel() >= currentUserRole.getLevel())
            throw new IllegalArgumentException(
                    "Cannot reset password of a user with equal or higher role level");

        UserRepresentation targetUser = keycloak.realm(REALM).users().get(userId).toRepresentation();

        if (!Boolean.TRUE.equals(targetUser.isEmailVerified()))
            throw new IllegalStateException(
                    "Cannot send password reset — user email is not verified yet");

        keycloak.realm(REALM).users().get(userId)
                .executeActionsEmail(List.of("UPDATE_PASSWORD"));
    }

    // ================================================================
    // FORGOT PASSWORD
    // ================================================================
    @Override
    public void forgotPassword(String email) {
        List<UserRepresentation> users = keycloak.realm(REALM).users().searchByEmail(email, true);
        if (users.isEmpty()) return;

        keycloak.realm(REALM).users().get(users.get(0).getId())
                .executeActionsEmail(List.of("UPDATE_PASSWORD"));
    }

    // ================================================================
    // ASSIGN ROLE TO USER
    // ================================================================
    @Override
    @Transactional
    public UserMapperResponseDTO assignRoleToUser(String userId, Long roleMetadataId) {

        RoleMetadata currentUserRole = getCurrentUserRole();
        RoleMetadata targetRole = roleMetadataRepository.findById(roleMetadataId)
                .orElseThrow(() -> new RuntimeException("Role not found: " + roleMetadataId));

        if (targetRole.getName().equalsIgnoreCase(SUPER_ADMIN))
            throw new IllegalArgumentException("Cannot assign SUPER_ADMIN role");

        if (targetRole.getLevel() >= currentUserRole.getLevel())
            throw new IllegalArgumentException("Cannot assign a role with level >= your own level");

        List<RoleRepresentation> oldRoles = keycloak.realm(REALM)
                .users().get(userId).roles().realmLevel().listAll().stream()
                .filter(r -> !r.getName().startsWith("default-roles")
                        && !r.getName().equals("offline_access")
                        && !r.getName().equals("uma_authorization"))
                .collect(Collectors.toList());

        if (!oldRoles.isEmpty()) {
            keycloak.realm(REALM).users().get(userId)
                    .roles().realmLevel().remove(oldRoles);
        }

        RoleRepresentation newRoleRep = keycloak.realm(REALM)
                .roles().get(targetRole.getName()).toRepresentation();
        keycloak.realm(REALM).users().get(userId)
                .roles().realmLevel().add(List.of(newRoleRep));

        UserMapperEntity existingMapper = userMapperRepository
                .findByKeycloakId(userId)
                .orElseThrow(() -> new RuntimeException(
                        "UserMapper not found for keycloakId: " + userId));

        Long deptId = existingMapper.getDepartmentId();

        UserRepresentation updated = keycloak.realm(REALM).users().get(userId).toRepresentation();
        syncToUserMapper(userId, updated, targetRole, deptId);

        return readFromMapper(userId);
    }

    // ================================================================
    // UPDATE PHOTO URL — called after Supabase upload
    // ================================================================
    @Override
    @Transactional
    public void updatePhotoUrl(String keycloakId, String photoUrl) {

        UserMapperEntity entity = userMapperRepository
                .findByKeycloakId(keycloakId)
                .orElseThrow(() -> new RuntimeException(
                        "UserMapper not found for keycloakId: " + keycloakId));

        entity.setPhotoUrl(photoUrl);
        userMapperRepository.save(entity);

        UserRepresentation kcUser = keycloak.realm(REALM)
                .users().get(keycloakId).toRepresentation();

        Map<String, List<String>> attrs = kcUser.getAttributes() != null
                ? new HashMap<>(kcUser.getAttributes())
                : new HashMap<>();

        attrs.put("photoUrl", List.of(photoUrl));
        kcUser.setAttributes(attrs);

        keycloak.realm(REALM).users().get(keycloakId).update(kcUser);

        log.info("photoUrl updated for keycloakId={}: {}", keycloakId, photoUrl);
    }

    // ================================================================
    // GET USER BY ID
    // ================================================================
    @Override
    public UserMapperResponseDTO getUserById(String keycloakId) {
        UserMapperEntity entity = userMapperRepository.findByKeycloakId(keycloakId)
                .orElseThrow(() -> new RuntimeException(
                        "User not found for keycloakId: " + keycloakId));

        // Lightweight sync — only if local DB says false
        syncEmailVerifiedIfNeeded(entity);

        return userMapperEntityMapper.toResponseDTO(entity);
    }

    // ================================================================
    // GET ALL — paginated
    // ================================================================
    @Override
    public Page<UserMapperResponseDTO> getAllUsers(Pageable pageable) {
        Page<UserMapperEntity> page = userMapperRepository.findAll(pageable);
        return enrichUsersPage(page, pageable);
    }

    // ================================================================
    // SEARCH — paginated
    // ================================================================
    @Override
    public Page<UserMapperResponseDTO> searchUsers(UserSearchCriteria criteria, Pageable pageable) {
        Page<UserMapperEntity> page = userMapperRepository.findAll(
                UserMapperSpecification.withFilters(criteria),
                pageable
        );
        return enrichUsersPage(page, pageable);
    }

    @Override
    public Page<UserMapperResponseDTO> searchUsersPrioritized(
            UserPrioritizedSearchRequest request,
            Pageable pageable
    ) {
        UserSearchCriteria criteria = request != null && request.getCriteria() != null
                ? request.getCriteria()
                : new UserSearchCriteria();

        List<String> priorityUserIds = request != null && request.getPriorityUserIds() != null
                ? request.getPriorityUserIds()
                : List.of();

        List<UserMapperEntity> allMatchingUsers = userMapperRepository.findAll(
                UserMapperSpecification.withFilters(criteria)
        );

        Map<String, Integer> priorityOrder = new HashMap<>();
        for (int i = 0; i < priorityUserIds.size(); i++) {
            priorityOrder.put(priorityUserIds.get(i), i);
        }

        allMatchingUsers.sort((u1, u2) -> {
            boolean p1 = priorityOrder.containsKey(u1.getKeycloakId());
            boolean p2 = priorityOrder.containsKey(u2.getKeycloakId());

            if (p1 && p2) {
                return Integer.compare(
                        priorityOrder.get(u1.getKeycloakId()),
                        priorityOrder.get(u2.getKeycloakId())
                );
            }

            if (p1) return -1;
            if (p2) return 1;

            String n1 = Optional.ofNullable(u1.getLastName()).orElse("");
            String n2 = Optional.ofNullable(u2.getLastName()).orElse("");

            return n1.compareToIgnoreCase(n2);
        });

        int total = allMatchingUsers.size();

        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), total);

        List<UserMapperEntity> pageContent = start >= total
                ? List.of()
                : allMatchingUsers.subList(start, end);

        Page<UserMapperEntity> page = new PageImpl<>(pageContent, pageable, total);

        return enrichUsersPage(page, pageable);
    }

    // ================================================================
    // INTER-SERVICE — by keycloakId
    // ================================================================
    @Override
    public UserMapperResponseDTO getUserMapperByKeycloakId(String keycloakId) {
        return userMapperRepository.findByKeycloakId(keycloakId)
                .map(userMapperEntityMapper::toResponseDTO)
                .orElseThrow(() -> new RuntimeException(
                        "UserMapper not found for keycloakId: " + keycloakId));
    }

    // ================================================================
    // INTER-SERVICE — by local PK
    // ================================================================
    @Override
    public UserMapperResponseDTO getUserMapperById(Long id) {
        return userMapperRepository.findById(id)
                .map(userMapperEntityMapper::toResponseDTO)
                .orElseThrow(() -> new RuntimeException("UserMapper not found for id: " + id));
    }

    // ================================================================
    // INTER-SERVICE — by departmentId
    // ================================================================
    @Override
    public List<UserMapperResponseDTO> getUsersByDepartmentId(Long departmentId) {
        return userMapperRepository.findByDepartmentId(departmentId)
                .stream()
                .map(userMapperEntityMapper::toResponseDTOLight)
                .collect(Collectors.toList());
    }

    // ================================================================
    // INTER-SERVICE — by keycloakIds batch
    // ================================================================
    @Override
    public List<UserMapperResponseDTO> getUsersByKeycloakIds(List<String> keycloakIds) {
        if (keycloakIds == null || keycloakIds.isEmpty()) return List.of();

        return userMapperRepository.findAllByKeycloakIdIn(keycloakIds)
                .stream()
                .map(userMapperEntityMapper::toResponseDTO)
                .toList();
    }

    // ================================================================
    // PROFESSIONS — distinct list for dropdown
    // ================================================================
    @Override
    @Transactional(readOnly = true)
    public List<String> getAllProfessions() {
        return userMapperRepository.findDistinctProfessions();
    }
}