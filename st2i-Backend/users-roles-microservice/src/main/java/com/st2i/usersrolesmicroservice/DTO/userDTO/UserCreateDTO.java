package com.st2i.usersrolesmicroservice.DTO.userDTO;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserCreateDTO {

    // ===== KEYCLOAK FIELDS =====
    @NotBlank
    @Size(min = 3, max = 255)
    private String username;

    @NotBlank
    @Size(max = 255)
    private String firstName;

    @NotBlank
    @Size(max = 255)
    private String lastName;

    @NotBlank
    @Email
    @Size(max = 255)
    private String email;

    // password NOT here — auto-generated in backend, sent by email

    @NotNull
    private Boolean isActive;

    // ===== CUSTOM ATTRIBUTES =====
    @NotBlank
    @Size(min = 8, max = 8)
    @Pattern(regexp = "^[0-9]{8}$", message = "CIN must be 8 digits")
    private String cin;

    @NotBlank
    @Pattern(regexp = "^[0-9]{8}$", message = "Phone must be 8 digits")
    private String phone;

    private String photoUrl;

    @NotBlank
    @Pattern(regexp = "^(Male|Female)$", message = "Sex must be Male or Female")
    private String sex;

    @NotBlank
    @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2}$", message = "Date must be YYYY-MM-DD")
    private String hireDate;

    @NotBlank
    @Size(min = 2, max = 30)
    private String profession;

    // ===== ROLE =====
    // roleMetadataId used — enables hierarchy check before assignment
    @NotNull(message = "Role is required")
    private Long roleMetadataId;

    // ===== DEPARTMENT =====
    // nullable — ADMIN and SUPER_ADMIN are not assigned to any department
    private Long departmentId;
}