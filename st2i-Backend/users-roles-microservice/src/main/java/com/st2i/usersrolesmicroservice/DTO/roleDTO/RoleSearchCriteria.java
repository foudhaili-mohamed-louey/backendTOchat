package com.st2i.usersrolesmicroservice.DTO.roleDTO;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoleSearchCriteria {
    private String name;
    private Boolean isSystemRole;
}