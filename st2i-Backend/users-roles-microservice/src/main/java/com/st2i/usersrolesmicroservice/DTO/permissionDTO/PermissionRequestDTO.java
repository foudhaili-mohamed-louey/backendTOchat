package com.st2i.usersrolesmicroservice.DTO.permissionDTO;

import com.st2i.usersrolesmicroservice.entity.PermissionAction;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PermissionRequestDTO {


    private PermissionAction action;
    private Long moduleId;
}