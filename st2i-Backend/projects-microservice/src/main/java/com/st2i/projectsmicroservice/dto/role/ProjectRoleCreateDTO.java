package com.st2i.projectsmicroservice.dto.role;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjectRoleCreateDTO {

    @NotBlank
    private String name;

    private String description;

    private Boolean uniqueRole;

    @NotNull
    @Min(1)
    private Integer hierarchyLevel;

    @NotNull
    private Long roleCategoryId;
}