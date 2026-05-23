package com.st2i.projectsmicroservice.dto.team;

import com.st2i.projectsmicroservice.entity.team.TeamStatus;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TeamResponseDTO {

    private Long id;

    private String name;

    private String description;

    private TeamStatus status;

    private Long projectId;

    private String projectName;

    private List<TeamMemberResponseDTO> members;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}