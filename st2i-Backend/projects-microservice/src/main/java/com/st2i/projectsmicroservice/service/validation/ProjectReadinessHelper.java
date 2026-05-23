package com.st2i.projectsmicroservice.service.impl.validation;

import com.st2i.projectsmicroservice.entity.project.Project;
import com.st2i.projectsmicroservice.entity.project.ProjectStatus;
import org.springframework.stereotype.Component;

@Component
public class ProjectReadinessHelper {

    public void refreshProjectStatus(Project project) {
        if (project == null || project.getStatus() == null) {
            return;
        }

        if (project.getStatus() != ProjectStatus.DRAFT
                && project.getStatus() != ProjectStatus.READY) {
            return;
        }

        boolean hasTeam = project.getTeam() != null;
        boolean hasDepartments = project.getDepartments() != null
                && !project.getDepartments().isEmpty();

        project.setStatus(
                hasTeam && hasDepartments
                        ? ProjectStatus.READY
                        : ProjectStatus.DRAFT
        );
    }

    public boolean isPreparationStatus(Project project) {
        return project != null
                && (project.getStatus() == ProjectStatus.DRAFT
                || project.getStatus() == ProjectStatus.READY);
    }

    public boolean isExecutionStatus(Project project) {
        return project != null
                && (project.getStatus() == ProjectStatus.RUNNING
                || project.getStatus() == ProjectStatus.ON_HOLD);
    }

    public boolean isFinalStatus(Project project) {
        return project != null
                && (project.getStatus() == ProjectStatus.ENDED
                || project.getStatus() == ProjectStatus.CANCELLED);
    }
}