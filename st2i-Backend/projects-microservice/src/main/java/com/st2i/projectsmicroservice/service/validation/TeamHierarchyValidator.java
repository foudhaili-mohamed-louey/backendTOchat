package com.st2i.projectsmicroservice.service.impl.validation;

import com.st2i.projectsmicroservice.entity.role.ProjectRole;
import com.st2i.projectsmicroservice.entity.team.TeamMember;
import com.st2i.projectsmicroservice.exception.BadRequestException;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

@Component
public class TeamHierarchyValidator {

    public void validateNoCycle(TeamMember member, TeamMember supervisor) {
        if (member == null || supervisor == null) {
            return;
        }

        if (member.getId() != null && member.getId().equals(supervisor.getId())) {
            throw new BadRequestException("A member cannot supervise himself.");
        }

        Set<Long> visitedIds = new HashSet<>();
        TeamMember current = supervisor;

        while (current != null) {
            if (current.getId() != null && !visitedIds.add(current.getId())) {
                throw new BadRequestException("Cycle detected in team hierarchy.");
            }

            if (member.getId() != null && member.getId().equals(current.getId())) {
                throw new BadRequestException("Cycle detected in team hierarchy.");
            }

            current = current.getSupervisor();
        }
    }

    public void validateSupervisorRoleLevel(TeamMember member, TeamMember supervisor) {
        if (member == null || supervisor == null) {
            return;
        }

        ProjectRole memberRole = member.getProjectRole();
        ProjectRole supervisorRole = supervisor.getProjectRole();

        if (memberRole == null || supervisorRole == null) {
            throw new BadRequestException("Both member and supervisor must have project roles.");
        }

        Integer memberLevel = memberRole.getHierarchyLevel();
        Integer supervisorLevel = supervisorRole.getHierarchyLevel();

        if (memberLevel == null || supervisorLevel == null) {
            throw new BadRequestException("Project role hierarchy level is required.");
        }

        if (supervisorLevel >= memberLevel) {
            throw new BadRequestException(
                    "Invalid hierarchy: supervisor role must have a higher authority level than member role."
            );
        }
    }

    public void validateSupervisor(TeamMember member, TeamMember supervisor) {
        validateNoCycle(member, supervisor);
        validateSupervisorRoleLevel(member, supervisor);
    }
}