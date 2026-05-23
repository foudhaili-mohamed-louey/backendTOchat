package com.st2i.departmentmicroservice.dto.feign;

import lombok.*;
import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserMapperResponseDTO {

    private Long   id;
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
    private Long   roleMetadataId;
    private String roleName;
    private Integer roleLevel;
    private Long   departmentId;
}