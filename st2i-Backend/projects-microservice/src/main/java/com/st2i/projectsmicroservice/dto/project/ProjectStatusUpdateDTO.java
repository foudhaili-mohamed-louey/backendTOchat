package com.st2i.projectsmicroservice.dto.project;

import com.st2i.projectsmicroservice.entity.project.ProjectStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ProjectStatusUpdateDTO {

    @NotNull(message = "Target status is required")
    private ProjectStatus status;
}