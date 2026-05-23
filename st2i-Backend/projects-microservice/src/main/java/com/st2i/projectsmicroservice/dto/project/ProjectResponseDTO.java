package com.st2i.projectsmicroservice.dto.project;

import com.st2i.projectsmicroservice.entity.project.ProjectStatus;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjectResponseDTO {

    private Long id;

    private String name;

    private String description;

    private ProjectStatus status;

    private LocalDate startDate;

    private LocalDate endDate;

    private BigDecimal budget;

    private String clientName;

    private Boolean active;

    private Long teamId;

    private String teamName;

    private List<Long> departmentIds;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}