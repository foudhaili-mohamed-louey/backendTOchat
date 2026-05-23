package com.st2i.usersrolesmicroservice.DTO.rbacDTO;

import lombok.*;

import java.util.List;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CurrentUserPermissionsDTO {

    private Long roleMetadataId;
    private String roleName;
    private Integer roleLevel;
    private Boolean isSystemRole;

    // Example:
    // "gestion des utilisateurs": ["CREATE", "READ"]
    // "gestion des projets": ["READ", "UPDATE"]
    private Map<String, List<String>> permissions;
}