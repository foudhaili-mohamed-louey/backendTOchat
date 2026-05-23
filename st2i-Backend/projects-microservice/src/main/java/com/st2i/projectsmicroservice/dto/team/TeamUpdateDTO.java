package com.st2i.projectsmicroservice.dto.team;

import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TeamUpdateDTO {

    @Size(max = 150)
    private String name;

    private String description;
}