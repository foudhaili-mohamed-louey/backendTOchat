package com.st2i.projectsmicroservice.dto.role;

import jakarta.validation.constraints.Min;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjectRoleUpdateDTO {

    private String name;

    private String description;

    private Boolean uniqueRole;

    @Min(1)
    private Integer hierarchyLevel;

    private Long roleCategoryId;
}