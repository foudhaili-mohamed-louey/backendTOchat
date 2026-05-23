package com.st2i.usersrolesmicroservice.DTO.userDTO;

import lombok.*;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserMapperResponseDTO {


    private Long id;
    private String keycloakId;
    private String username;
    private String firstName;
    private String lastName;
    private String email;
    private Boolean emailVerified;
    private String photoUrl;
    private String profession;
    private String phone;
    private String sex;
    private LocalDate hireDate;
    private Boolean isActive;

    // ===== ROLE INFO (from RoleMetadata join) =====
    private Long roleMetadataId;
    private String roleName;
    private Integer roleLevel;

    // ===== DEPARTMENT =====
    private Long departmentId;
    private String departmentName;
    private String departmentCode;
    private String departmentType;
}