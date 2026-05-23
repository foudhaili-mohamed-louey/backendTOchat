package com.st2i.projectsmicroservice.service.impl.validation;

import com.st2i.projectsmicroservice.entity.project.ProjectStatus;
import com.st2i.projectsmicroservice.exception.InvalidStateException;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Set;

@Component
public class ProjectStatusValidator {

    private static final Map<ProjectStatus, Set<ProjectStatus>> ALLOWED_TRANSITIONS = Map.of(

            ProjectStatus.DRAFT,
            Set.of(
                    ProjectStatus.CANCELLED
            ),

            ProjectStatus.READY,
            Set.of(
                    ProjectStatus.RUNNING,
                    ProjectStatus.CANCELLED
            ),

            ProjectStatus.RUNNING,
            Set.of(
                    ProjectStatus.ON_HOLD,
                    ProjectStatus.ENDED,
                    ProjectStatus.CANCELLED
            ),

            ProjectStatus.ON_HOLD,
            Set.of(
                    ProjectStatus.RUNNING,
                    ProjectStatus.ENDED,
                    ProjectStatus.CANCELLED
            ),

            ProjectStatus.ENDED,
            Set.of(),

            ProjectStatus.CANCELLED,
            Set.of()
    );

    public void validateTransition(ProjectStatus currentStatus, ProjectStatus newStatus) {

        if (newStatus == null || currentStatus == newStatus) {
            return;
        }

        Set<ProjectStatus> allowedStatuses =
                ALLOWED_TRANSITIONS.getOrDefault(currentStatus, Set.of());

        if (!allowedStatuses.contains(newStatus)) {
            throw new InvalidStateException(
                    "Invalid project status transition from "
                            + currentStatus
                            + " to "
                            + newStatus
            );
        }
    }
}