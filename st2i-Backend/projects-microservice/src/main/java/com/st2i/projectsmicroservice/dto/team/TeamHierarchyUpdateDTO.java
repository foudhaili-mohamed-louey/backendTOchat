package com.st2i.projectsmicroservice.dto.team;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TeamHierarchyUpdateDTO {

    private Long memberId;

    private Long supervisorId;
}