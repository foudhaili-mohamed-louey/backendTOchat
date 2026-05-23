package com.st2i.usersrolesmicroservice.DTO.rolePermissionDTO;

import com.st2i.usersrolesmicroservice.DTO.permissionDTO.PermissionResponseDTO;
import lombok.*;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RolePermissionResponseDTO {

    // replaced roleName String with proper role info
    private Long roleMetadataId;
    private String roleName;
    private Integer roleLevel;

    private List<PermissionResponseDTO> permissions;
}