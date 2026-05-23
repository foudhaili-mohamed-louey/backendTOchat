package com.st2i.projectsmicroservice.service.project.impl;

import com.st2i.projectsmicroservice.client.DepartmentClient;
import com.st2i.projectsmicroservice.dto.external.DepartmentDTO;
import com.st2i.projectsmicroservice.dto.project.*;
import com.st2i.projectsmicroservice.entity.project.Project;
import com.st2i.projectsmicroservice.entity.project.ProjectDepartment;
import com.st2i.projectsmicroservice.entity.project.ProjectStatus;
import com.st2i.projectsmicroservice.entity.team.Team;
import com.st2i.projectsmicroservice.entity.team.TeamStatus;
import com.st2i.projectsmicroservice.exception.BadRequestException;
import com.st2i.projectsmicroservice.exception.ResourceNotFoundException;
import com.st2i.projectsmicroservice.mapper.project.ProjectMapper;
import com.st2i.projectsmicroservice.repository.project.ProjectDepartmentRepository;
import com.st2i.projectsmicroservice.repository.project.ProjectRepository;
import com.st2i.projectsmicroservice.repository.team.TeamRepository;
import com.st2i.projectsmicroservice.service.impl.validation.ProjectReadinessHelper;
import com.st2i.projectsmicroservice.service.impl.validation.ProjectStatusValidator;
import com.st2i.projectsmicroservice.service.project.ProjectService;
import com.st2i.projectsmicroservice.specification.project.ProjectSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final TeamRepository teamRepository;
    private final ProjectDepartmentRepository projectDepartmentRepository;
    private final ProjectMapper projectMapper;
    private final ProjectReadinessHelper projectReadinessHelper;
    private final ProjectStatusValidator projectStatusValidator;
    private final DepartmentClient departmentClient;

    @Override
    @Transactional
    public ProjectResponseDTO create(ProjectCreateDTO dto) {
        Project project = projectMapper.toEntity(dto);
        project.setStatus(ProjectStatus.DRAFT);
        project.setActive(true);

        return projectMapper.toResponse(projectRepository.save(project));
    }

    @Override
    @Transactional
    public ProjectResponseDTO update(Long id, ProjectUpdateDTO dto) {
        Project project = findProject(id);

        validateProjectCanBeUpdated(project, dto);

        if (dto.getStatus() != null) {
            projectStatusValidator.validateTransition(project.getStatus(), dto.getStatus());
        }

        projectMapper.updateEntityFromDto(dto, project);

        return projectMapper.toResponse(projectRepository.save(project));
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponseDTO getById(Long id) {
        return projectMapper.toResponse(findProject(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProjectResponseDTO> getAll(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

        return projectRepository
                .findAll(ProjectSpecification.withCriteria(null), pageable)
                .map(projectMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProjectResponseDTO> search(ProjectSearchCriteriaDTO criteria, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

        return projectRepository
                .findAll(ProjectSpecification.withCriteria(criteria), pageable)
                .map(projectMapper::toResponse);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Project project = findProject(id);

        if (project.getStatus() == ProjectStatus.RUNNING || project.getStatus() == ProjectStatus.ON_HOLD) {
            throw new BadRequestException("Cannot delete a running or on-hold project. End or cancel it first.");
        }

        project.setActive(false);

        projectRepository.save(project);
    }

    @Override
    @Transactional
    public ProjectResponseDTO assignTeam(Long projectId, Long teamId) {
        Project project = findProject(projectId);
        Team team = findTeam(teamId);

        validateProjectIsInPreparationZone(project, "assign a team");

        if (team.getProject() != null && !team.getProject().getId().equals(projectId)) {
            throw new BadRequestException("This team is already assigned to another project.");
        }

        if (project.getTeam() != null && !project.getTeam().getId().equals(teamId)) {
            Team oldTeam = project.getTeam();
            oldTeam.setProject(null);
            oldTeam.setStatus(TeamStatus.FREE);
            teamRepository.save(oldTeam);
        }

        team.setProject(project);
        team.setStatus(TeamStatus.ASSIGNED);
        teamRepository.save(team);

        project.setTeam(team);
        projectReadinessHelper.refreshProjectStatus(project);

        return projectMapper.toResponse(projectRepository.save(project));
    }

    @Override
    @Transactional
    public ProjectResponseDTO removeTeam(Long projectId) {
        Project project = findProject(projectId);

        validateProjectIsInPreparationZone(project, "remove a team");

        Team team = project.getTeam();

        if (team != null) {
            team.setProject(null);
            team.setStatus(TeamStatus.FREE);
            teamRepository.save(team);
            project.setTeam(null);
        }

        projectReadinessHelper.refreshProjectStatus(project);

        return projectMapper.toResponse(projectRepository.save(project));
    }

    @Override
    @Transactional
    public ProjectResponseDTO assignDepartment(Long projectId, Long departmentId, String assignedBy) {
        Project project = findProject(projectId);

        validateProjectIsInPreparationZone(project, "assign a department");

        DepartmentDTO department = validateDepartmentExistsAndIsActiveOperational(departmentId);

        if (projectDepartmentRepository.existsByProjectIdAndDepartmentId(projectId, department.getId())) {
            throw new BadRequestException("Department already assigned to this project.");
        }

        ProjectDepartment projectDepartment = ProjectDepartment.builder()
                .departmentId(department.getId())
                .assignedBy(assignedBy)
                .project(project)
                .build();

        project.getDepartments().add(projectDepartment);

        projectReadinessHelper.refreshProjectStatus(project);

        return projectMapper.toResponse(projectRepository.save(project));
    }

    @Override
    @Transactional
    public ProjectResponseDTO removeDepartment(Long projectId, Long departmentId) {
        Project project = findProject(projectId);

        validateProjectIsInPreparationZone(project, "remove a department");

        boolean removed = project.getDepartments().removeIf(
                dep -> dep.getDepartmentId().equals(departmentId)
        );

        if (!removed) {
            throw new ResourceNotFoundException("Department assignment not found.");
        }

        projectReadinessHelper.refreshProjectStatus(project);

        return projectMapper.toResponse(projectRepository.save(project));
    }

    @Override
    @Transactional
    public ProjectResponseDTO changeStatus(Long projectId, ProjectStatusUpdateDTO dto) {
        Project project = findProject(projectId);

        if (dto.getStatus() == null) {
            throw new BadRequestException("New status is required.");
        }

        if (dto.getStatus() == ProjectStatus.RUNNING && project.getStatus() == ProjectStatus.READY) {
            boolean hasTeam = project.getTeam() != null;
            boolean hasDepartments = project.getDepartments() != null && !project.getDepartments().isEmpty();

            if (!hasTeam || !hasDepartments) {
                throw new BadRequestException("Project must have a team and at least one department before starting.");
            }
        }

        projectStatusValidator.validateTransition(project.getStatus(), dto.getStatus());
        project.setStatus(dto.getStatus());

        return projectMapper.toResponse(projectRepository.save(project));
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isDepartmentDeactivationBlocked(Long departmentId) {
        if (departmentId == null) {
            throw new BadRequestException("Department id is required.");
        }

        return projectDepartmentRepository.existsBlockingProjectForDepartment(
                departmentId,
                List.of(
                        ProjectStatus.DRAFT,
                        ProjectStatus.READY,
                        ProjectStatus.RUNNING,
                        ProjectStatus.ON_HOLD
                )
        );
    }

    private Project findProject(Long id) {
        return projectRepository.findWithTeamAndDepartmentsByIdAndActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + id));
    }

    private Team findTeam(Long id) {
        return teamRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Team not found with id: " + id));
    }

    private void validateProjectIsInPreparationZone(Project project, String action) {
        if (!projectReadinessHelper.isPreparationStatus(project)) {
            throw new BadRequestException(
                    "Cannot " + action + " when project status is " + project.getStatus()
            );
        }
    }

    private void validateProjectCanBeUpdated(Project project, ProjectUpdateDTO dto) {
        if (projectReadinessHelper.isFinalStatus(project)) {
            throw new BadRequestException("Cannot update an ended or cancelled project.");
        }

        if (projectReadinessHelper.isExecutionStatus(project)) {
            if (hasCriticalChanges(project, dto)) {
                throw new BadRequestException(
                        "Only limited information can be updated when project is running or on hold."
                );
            }
        }
    }

    private boolean hasCriticalChanges(Project project, ProjectUpdateDTO dto) {
        if (dto.getName() != null && !Objects.equals(dto.getName(), project.getName())) {
            return true;
        }

        if (dto.getClientName() != null && !Objects.equals(dto.getClientName(), project.getClientName())) {
            return true;
        }

        if (dto.getBudget() != null && !Objects.equals(dto.getBudget(), project.getBudget())) {
            return true;
        }

        return false;
    }

    private DepartmentDTO validateDepartmentExistsAndIsActiveOperational(Long departmentId) {
        List<DepartmentDTO> departments;

        try {
            departments = departmentClient.getDepartmentsByIds(List.of(departmentId));
        } catch (Exception e) {
            throw new BadRequestException("Department service unavailable.");
        }

        if (departments == null || departments.isEmpty()) {
            throw new BadRequestException("Department not found.");
        }

        DepartmentDTO department = departments.get(0);

        if (!Boolean.TRUE.equals(department.getActive())) {
            throw new BadRequestException("Department is not active.");
        }

        if (department.getType() == null || !department.getType().equalsIgnoreCase("OPERATIONAL")) {
            throw new BadRequestException("Only operational departments can be assigned to projects.");
        }

        return department;
    }
}