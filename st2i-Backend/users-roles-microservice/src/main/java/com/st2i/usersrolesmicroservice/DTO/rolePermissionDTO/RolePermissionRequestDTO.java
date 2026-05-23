package com.st2i.usersrolesmicroservice.DTO.rolePermissionDTO;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RolePermissionRequestDTO {

    @NotNull(message = "Role metadata ID is required")
    private Long roleMetadataId;

    @NotEmpty(message = "Permission IDs cannot be empty")
    private List<Long> permissionIds;
}