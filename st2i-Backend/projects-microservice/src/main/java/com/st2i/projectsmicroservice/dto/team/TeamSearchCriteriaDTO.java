package com.st2i.projectsmicroservice.dto.team;

import com.st2i.projectsmicroservice.entity.team.TeamStatus;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TeamSearchCriteriaDTO {

    private String keyword;

    private TeamStatus status;

    private Long projectId;
}