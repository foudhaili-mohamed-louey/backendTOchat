package com.st2i.projectsmicroservice.dto.role;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjectRoleResponseDTO {

    private Long id;

    private String name;

    private String description;

    private Boolean uniqueRole;

    private Integer hierarchyLevel;

    private Boolean active;

    private Long roleCategoryId;

    private String roleCategoryName;

    private String roleCategoryColor;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}