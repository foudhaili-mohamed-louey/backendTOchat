package com.st2i.usersrolesmicroservice.DTO.userDTO;

import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserResponseDTO {

    // ===== KEYCLOAK FIELDS =====
    private String id;          // Keycloak UUID
    private String username;
    private String firstName;
    private String lastName;
    private String email;
    private Boolean emailVerified;
    private Boolean isActive;
    private LocalDateTime createdAt;

    // ===== CUSTOM ATTRIBUTES =====
    private String cin;
    private String phone;
    private String photoUrl;
    private String sex;
    private LocalDate hireDate;
    private String profession;

    // ===== ROLE INFO =====
    private Long roleMetadataId;
    private String roleName;
    private Integer roleLevel;
    private Boolean isSystemRole;

    // ===== DEPARTMENT INFO =====
    // null if user is ADMIN or SUPER_ADMIN — they are not assigned to any department
    private Long departmentId;
    private String departmentName;
    private String departmentCode;
}