package com.st2i.projectsmicroservice.dto.external;

import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserDTO {

    private String keycloakId;

    private String username;

    private String firstName;

    private String lastName;

    private String email;

    private String photoUrl;

    private String profession;

    private String phone;

    private String sex;

    private LocalDate hireDate;

    private Boolean isActive;

    private String roleName;

    private Integer roleLevel;

    private Long departmentId;

    private String departmentName;

    private String departmentCode;

    private String departmentType;
}