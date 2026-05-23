package com.st2i.projectsmicroservice.dto.role;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoleCategoryUpdateDTO {

    private String name;

    private String description;

    private String color;
}