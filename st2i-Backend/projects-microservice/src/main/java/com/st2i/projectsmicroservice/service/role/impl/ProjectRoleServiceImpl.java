package com.st2i.projectsmicroservice.service.role.impl;

import com.st2i.projectsmicroservice.dto.role.*;
import com.st2i.projectsmicroservice.entity.project.ProjectStatus;
import com.st2i.projectsmicroservice.entity.role.ProjectRole;
import com.st2i.projectsmicroservice.entity.role.RoleCategory;
import com.st2i.projectsmicroservice.exception.BadRequestException;
import com.st2i.projectsmicroservice.exception.ResourceNotFoundException;
import com.st2i.projectsmicroservice.mapper.role.ProjectRoleMapper;
import com.st2i.projectsmicroservice.repository.role.ProjectRoleRepository;
import com.st2i.projectsmicroservice.repository.role.RoleCategoryRepository;
import com.st2i.projectsmicroservice.repository.team.TeamMemberRepository;
import com.st2i.projectsmicroservice.service.role.ProjectRoleService;
import com.st2i.projectsmicroservice.specification.role.ProjectRoleSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ProjectRoleServiceImpl implements ProjectRoleService {

    private final ProjectRoleRepository projectRoleRepository;
    private final RoleCategoryRepository roleCategoryRepository;
    private final TeamMemberRepository teamMemberRepository;
    private final ProjectRoleMapper projectRoleMapper;

    private static final Set<ProjectStatus> ACTIVE_PROJECT_STATUSES = Set.of(
            ProjectStatus.READY,
            ProjectStatus.RUNNING,
            ProjectStatus.ON_HOLD
    );

    @Override
    @Transactional
    public ProjectRoleResponseDTO create(ProjectRoleCreateDTO dto) {
        if (projectRoleRepository.existsByNameIgnoreCaseAndActiveTrue(dto.getName())) {
            throw new BadRequestException("Project role name already exists.");
        }

        RoleCategory category = findCategory(dto.getRoleCategoryId());

        ProjectRole role = projectRoleMapper.toEntity(dto);
        role.setRoleCategory(category);

        if (role.getUniqueRole() == null) {
            role.setUniqueRole(false);
        }

        if (role.getHierarchyLevel() == null) {
            role.setHierarchyLevel(5);
        }

        role.setActive(true);

        return projectRoleMapper.toResponse(projectRoleRepository.save(role));
    }

    @Override
    @Transactional
    public ProjectRoleResponseDTO update(Long id, ProjectRoleUpdateDTO dto) {
        ProjectRole role = findRole(id);

        if (Boolean.FALSE.equals(role.getActive())) {
            throw new BadRequestException("Cannot update an inactive project role.");
        }

        if (dto.getName() != null
                && !dto.getName().equalsIgnoreCase(role.getName())
                && projectRoleRepository.existsByNameIgnoreCaseAndActiveTrue(dto.getName())) {
            throw new BadRequestException("Project role name already exists.");
        }

        boolean roleAlreadyUsed = teamMemberRepository.existsByProjectRoleId(id);

        if (roleAlreadyUsed) {
            validateHistoricalSafeFields(role, dto);
        }

        projectRoleMapper.updateEntityFromDto(dto, role);

        if (dto.getRoleCategoryId() != null) {
            role.setRoleCategory(findCategory(dto.getRoleCategoryId()));
        }

        return projectRoleMapper.toResponse(projectRoleRepository.save(role));
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectRoleResponseDTO getById(Long id) {
        return projectRoleMapper.toResponse(findRole(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProjectRoleResponseDTO> getAll(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

        ProjectRoleSearchCriteriaDTO criteria = ProjectRoleSearchCriteriaDTO.builder()
                .active(true)
                .build();

        return projectRoleRepository.findAll(ProjectRoleSpecification.withCriteria(criteria), pageable)
                .map(projectRoleMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProjectRoleResponseDTO> search(ProjectRoleSearchCriteriaDTO criteria, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

        if (criteria == null) {
            criteria = ProjectRoleSearchCriteriaDTO.builder()
                    .active(true)
                    .build();
        }

        if (criteria.getActive() == null) {
            criteria.setActive(true);
        }

        return projectRoleRepository.findAll(ProjectRoleSpecification.withCriteria(criteria), pageable)
                .map(projectRoleMapper::toResponse);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        ProjectRole role = findRole(id);

        if (Boolean.FALSE.equals(role.getActive())) {
            return;
        }

        boolean usedInActiveProjects = teamMemberRepository.existsRoleInActiveProjects(
                id,
                ACTIVE_PROJECT_STATUSES
        );

        if (usedInActiveProjects) {
            throw new BadRequestException(
                    "Cannot deactivate this project role because it is used by team members in active projects."
            );
        }

        role.setActive(false);
        projectRoleRepository.save(role);
    }

    private void validateHistoricalSafeFields(ProjectRole role, ProjectRoleUpdateDTO dto) {
        if (dto.getHierarchyLevel() != null
                && !Objects.equals(dto.getHierarchyLevel(), role.getHierarchyLevel())) {
            throw new BadRequestException(
                    "Cannot change hierarchy level because this project role is already used by team members. Create a new project role instead."
            );
        }

        if (dto.getUniqueRole() != null
                && !Objects.equals(dto.getUniqueRole(), role.getUniqueRole())) {
            throw new BadRequestException(
                    "Cannot change unique-role rule because this project role is already used by team members. Create a new project role instead."
            );
        }
    }

    private ProjectRole findRole(Long id) {
        return projectRoleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project role not found with id: " + id));
    }

    private RoleCategory findCategory(Long id) {
        return roleCategoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Role category not found with id: " + id));
    }
}