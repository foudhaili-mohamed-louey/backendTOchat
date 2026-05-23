package com.st2i.projectsmicroservice.dto.team;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TeamMemberUpdateDTO {

    private Long supervisorId;

    private Long projectRoleId;
}