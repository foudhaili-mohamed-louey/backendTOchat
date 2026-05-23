package com.st2i.projectsmicroservice.dto.project;

import com.st2i.projectsmicroservice.entity.project.ProjectStatus;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjectSearchCriteriaDTO {

    private String keyword;

    private ProjectStatus status;

    private LocalDate startDateFrom;

    private LocalDate endDateTo;

    private String clientName;

    private Long teamId;
}