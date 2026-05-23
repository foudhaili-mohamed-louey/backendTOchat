package com.st2i.projectsmicroservice.dto.role;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjectRoleSearchCriteriaDTO {

    private String keyword;

    private Boolean uniqueRole;

    private Boolean active;

    private Long roleCategoryId;

    private Integer hierarchyLevel;
}