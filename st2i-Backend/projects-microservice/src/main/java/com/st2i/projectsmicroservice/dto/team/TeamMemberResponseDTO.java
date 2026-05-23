package com.st2i.projectsmicroservice.dto.team;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TeamMemberResponseDTO {

    private Long id;

    private String userId;

    private Long supervisorId;

    private String supervisorUserId;

    private Long projectRoleId;

    private String projectRoleName;

    private Integer hierarchyLevel;

    private String roleCategoryName;

    private String roleCategoryColor;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}