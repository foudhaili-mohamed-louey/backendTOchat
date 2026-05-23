package com.st2i.projectsmicroservice.dto.team;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TeamMemberCreateDTO {

    @NotBlank
    private String userId;

    private Long supervisorId;

    @NotNull
    private Long projectRoleId;
}