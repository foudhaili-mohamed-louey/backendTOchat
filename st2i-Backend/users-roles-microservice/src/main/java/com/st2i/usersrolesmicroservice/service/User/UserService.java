package com.st2i.usersrolesmicroservice.service.User;

import com.st2i.usersrolesmicroservice.DTO.userDTO.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface UserService {

    // ===== ADMIN OPERATIONS =====
    UserMapperResponseDTO createUser(UserCreateDTO dto);
    UserMapperResponseDTO updateUserAsAdmin(String userId, UserAdminUpdateDTO dto);
    void deleteUser(String userId);
    void resetUserPassword(String userId);

    // ===== USER OWN PROFILE OPERATIONS =====
    UserMapperResponseDTO updateUserProfile(String userId, UserProfileUpdateDTO dto);
    void changePassword(String userId, UserPasswordChangeDTO dto);

    // ===== ROLE ASSIGNMENT =====
    UserMapperResponseDTO assignRoleToUser(String userId, Long roleMetadataId);

    // ===== FORGOT PASSWORD =====
    void forgotPassword(String email);

    // ===== PHOTO =====
    void updatePhotoUrl(String keycloakId, String photoUrl);

    // ===== QUERIES =====
    UserMapperResponseDTO getUserById(String keycloakId);
    Page<UserMapperResponseDTO> getAllUsers(Pageable pageable);
    Page<UserMapperResponseDTO> searchUsers(UserSearchCriteria criteria, Pageable pageable);
    List<String> getAllProfessions();
    Page<UserMapperResponseDTO> searchUsersPrioritized(
            UserPrioritizedSearchRequest request,
            Pageable pageable
    );

    // ===== INTER-SERVICE =====
    UserMapperResponseDTO getUserMapperByKeycloakId(String keycloakId);
    UserMapperResponseDTO getUserMapperById(Long id);
    List<UserMapperResponseDTO> getUsersByDepartmentId(Long departmentId);
    List<UserMapperResponseDTO> getUsersByKeycloakIds(List<String> keycloakIds);
}