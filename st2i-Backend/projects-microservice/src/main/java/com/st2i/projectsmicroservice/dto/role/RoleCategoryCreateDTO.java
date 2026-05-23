package com.st2i.projectsmicroservice.dto.role;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoleCategoryCreateDTO {

    @NotBlank
    private String name;

    private String description;

    private String color;
}