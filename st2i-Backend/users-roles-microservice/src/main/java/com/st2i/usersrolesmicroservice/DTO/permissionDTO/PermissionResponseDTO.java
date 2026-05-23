package com.st2i.usersrolesmicroservice.DTO.permissionDTO;

import com.st2i.usersrolesmicroservice.entity.PermissionAction;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PermissionResponseDTO {

    private Long id;
    private PermissionAction action;
    private Long moduleId;
    private String moduleName;
}