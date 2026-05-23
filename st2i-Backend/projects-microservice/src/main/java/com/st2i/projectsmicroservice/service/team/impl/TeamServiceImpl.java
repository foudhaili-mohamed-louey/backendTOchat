package com.st2i.projectsmicroservice.service.team.impl;

import com.st2i.projectsmicroservice.client.UserClient;
import com.st2i.projectsmicroservice.dto.team.*;
import com.st2i.projectsmicroservice.entity.role.ProjectRole;
import com.st2i.projectsmicroservice.entity.team.*;
import com.st2i.projectsmicroservice.exception.BadRequestException;
import com.st2i.projectsmicroservice.exception.ResourceNotFoundException;
import com.st2i.projectsmicroservice.mapper.team.TeamMapper;
import com.st2i.projectsmicroservice.mapper.team.TeamMemberMapper;
import com.st2i.projectsmicroservice.repository.role.ProjectRoleRepository;
import com.st2i.projectsmicroservice.repository.team.TeamMemberRepository;
import com.st2i.projectsmicroservice.repository.team.TeamRepository;
import com.st2i.projectsmicroservice.service.impl.validation.TeamHierarchyValidator;
import com.st2i.projectsmicroservice.service.team.TeamService;
import com.st2i.projectsmicroservice.specification.team.TeamSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TeamServiceImpl implements TeamService {

    private final TeamRepository teamRepository;
    private final TeamMemberRepository teamMemberRepository;
    private final ProjectRoleRepository projectRoleRepository;
    private final TeamMapper teamMapper;
    private final TeamMemberMapper teamMemberMapper;
    private final TeamHierarchyValidator teamHierarchyValidator;
    private final UserClient userClient;

    @Override
    @Transactional
    public TeamResponseDTO create(TeamCreateDTO dto) {
        if (teamRepository.existsByNameIgnoreCaseAndActiveTrue(dto.getName())) {
            throw new BadRequestException("A team with this name already exists.");
        }

        Team team = teamMapper.toEntity(dto);
        team.setStatus(TeamStatus.FREE);
        team.setActive(true);

        return teamMapper.toResponse(teamRepository.save(team));
    }

    @Override
    @Transactional
    public TeamResponseDTO update(Long id, TeamUpdateDTO dto) {
        Team team = findTeam(id);

        if (dto.getName() != null
                && teamRepository.existsByNameIgnoreCaseAndActiveTrueAndIdNot(dto.getName(), id)) {
            throw new BadRequestException("A team with this name already exists.");
        }

        teamMapper.updateEntityFromDto(dto, team);

        return teamMapper.toResponse(teamRepository.save(team));
    }

    @Override
    @Transactional(readOnly = true)
    public TeamResponseDTO getById(Long id) {
        return teamMapper.toResponse(findTeam(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TeamResponseDTO> getAll(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

        return teamRepository.findAll(
                (root, query, cb) -> cb.isTrue(root.get("active")),
                pageable
        ).map(teamMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TeamResponseDTO> search(TeamSearchCriteriaDTO criteria, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

        return teamRepository.findAll(TeamSpecification.withCriteria(criteria), pageable)
                .map(teamMapper::toResponse);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Team team = findTeam(id);

        if (team.getProject() != null || team.getStatus() == TeamStatus.ASSIGNED) {
            throw new BadRequestException("Cannot delete an assigned team. Remove it from project first.");
        }

        team.setActive(false);
        teamRepository.save(team);
    }

    @Override
    @Transactional
    public TeamResponseDTO addMember(Long teamId, TeamMemberCreateDTO dto) {
        Team team = findTeam(teamId);

        try {
            userClient.getUserByKeycloakId(dto.getUserId());
        } catch (Exception e) {
            throw new BadRequestException("User not found or user service unavailable.");
        }

        if (teamMemberRepository.existsByTeamIdAndUserId(teamId, dto.getUserId())) {
            throw new BadRequestException("User already exists in this team.");
        }

        ProjectRole role = findProjectRole(dto.getProjectRoleId());

        TeamMember supervisor = null;

        if (dto.getSupervisorId() != null) {
            supervisor = findMember(dto.getSupervisorId());

            if (!supervisor.getTeam().getId().equals(teamId)) {
                throw new BadRequestException("Supervisor must belong to the same team.");
            }

            TeamMember temporaryMember = TeamMember.builder()
                    .userId(dto.getUserId())
                    .team(team)
                    .supervisor(supervisor)
                    .projectRole(role)
                    .build();

            teamHierarchyValidator.validateSupervisorRoleLevel(temporaryMember, supervisor);
        }

        TeamMember member = TeamMember.builder()
                .userId(dto.getUserId())
                .team(team)
                .supervisor(supervisor)
                .projectRole(role)
                .build();

        team.getMembers().add(member);

        return teamMapper.toResponse(teamRepository.save(team));
    }

    @Override
    @Transactional
    public TeamResponseDTO updateMember(Long teamId, Long memberId, TeamMemberUpdateDTO dto) {
        Team team = findTeam(teamId);
        TeamMember member = findMember(memberId);

        if (!member.getTeam().getId().equals(teamId)) {
            throw new BadRequestException("Member does not belong to this team.");
        }

        if (dto.getProjectRoleId() != null) {
            member.setProjectRole(findProjectRole(dto.getProjectRoleId()));
        }

        if (dto.getSupervisorId() != null) {
            TeamMember supervisor = findMember(dto.getSupervisorId());

            if (!supervisor.getTeam().getId().equals(teamId)) {
                throw new BadRequestException("Supervisor must belong to the same team.");
            }

            member.setSupervisor(supervisor);
        }

        validateMemberHierarchyAfterUpdate(team, member);

        teamMemberRepository.save(member);

        return teamMapper.toResponse(team);
    }

    @Override
    @Transactional
    public TeamResponseDTO removeMember(Long teamId, Long memberId) {
        Team team = findTeam(teamId);
        TeamMember member = findMember(memberId);

        if (!member.getTeam().getId().equals(teamId)) {
            throw new BadRequestException("Member does not belong to this team.");
        }

        for (TeamMember child : team.getMembers()) {
            if (child.getSupervisor() != null && child.getSupervisor().getId().equals(memberId)) {
                child.setSupervisor(null);
            }
        }

        team.getMembers().remove(member);
        teamMemberRepository.delete(member);

        return teamMapper.toResponse(teamRepository.save(team));
    }

    @Override
    @Transactional
    public TeamResponseDTO saveHierarchy(Long teamId, List<TeamHierarchyUpdateDTO> hierarchy) {
        Team team = findTeam(teamId);

        if (hierarchy == null || hierarchy.isEmpty()) {
            throw new BadRequestException("Hierarchy cannot be empty.");
        }

        Map<Long, TeamMember> membersById = team.getMembers()
                .stream()
                .collect(Collectors.toMap(TeamMember::getId, Function.identity()));

        if (hierarchy.size() != membersById.size()) {
            throw new BadRequestException("Hierarchy must include all team members.");
        }

        long leaderCount = hierarchy.stream()
                .filter(item -> item.getSupervisorId() == null)
                .count();

        if (leaderCount != 1) {
            throw new BadRequestException("Hierarchy must contain exactly one leader.");
        }

        for (TeamHierarchyUpdateDTO item : hierarchy) {
            if (!membersById.containsKey(item.getMemberId())) {
                throw new BadRequestException("Invalid member in hierarchy.");
            }

            if (item.getSupervisorId() != null && !membersById.containsKey(item.getSupervisorId())) {
                throw new BadRequestException("Supervisor must belong to the same team.");
            }

            if (item.getSupervisorId() != null && item.getSupervisorId().equals(item.getMemberId())) {
                throw new BadRequestException("A member cannot supervise himself.");
            }
        }

        validateNoHierarchyCycle(hierarchy);
        validateHierarchyRoleLevels(hierarchy, membersById);

        for (TeamHierarchyUpdateDTO item : hierarchy) {
            TeamMember member = membersById.get(item.getMemberId());

            TeamMember supervisor = item.getSupervisorId() == null
                    ? null
                    : membersById.get(item.getSupervisorId());

            member.setSupervisor(supervisor);
        }

        teamMemberRepository.saveAll(team.getMembers());

        return teamMapper.toResponse(team);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TeamMemberResponseDTO> getValidSupervisors(Long teamId, Long memberId) {
        Team team = findTeam(teamId);
        TeamMember member = findMember(memberId);

        if (!member.getTeam().getId().equals(teamId)) {
            throw new BadRequestException("Member does not belong to this team.");
        }

        if (member.getProjectRole() == null || member.getProjectRole().getHierarchyLevel() == null) {
            throw new BadRequestException("Member project role hierarchy level is required.");
        }

        Integer memberLevel = member.getProjectRole().getHierarchyLevel();

        return team.getMembers()
                .stream()
                .filter(candidate -> !candidate.getId().equals(memberId))
                .filter(candidate -> candidate.getProjectRole() != null)
                .filter(candidate -> candidate.getProjectRole().getHierarchyLevel() != null)
                .filter(candidate -> candidate.getProjectRole().getHierarchyLevel() < memberLevel)
                .filter(candidate -> !wouldCreateCycle(member, candidate))
                .map(teamMemberMapper::toResponse)
                .toList();
    }

    private Team findTeam(Long id) {
        return teamRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Team not found with id: " + id));
    }

    private TeamMember findMember(Long id) {
        return teamMemberRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Team member not found with id: " + id));
    }

    private ProjectRole findProjectRole(Long id) {
        return projectRoleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project role not found with id: " + id));
    }

    private void validateNoHierarchyCycle(List<TeamHierarchyUpdateDTO> hierarchy) {
        Map<Long, Long> supervisorByMember = new java.util.HashMap<>();

        for (TeamHierarchyUpdateDTO item : hierarchy) {
            supervisorByMember.put(item.getMemberId(), item.getSupervisorId());
        }

        for (Long memberId : supervisorByMember.keySet()) {
            Set<Long> visited = new HashSet<>();
            Long current = memberId;

            while (supervisorByMember.get(current) != null) {
                Long supervisorId = supervisorByMember.get(current);

                if (!visited.add(supervisorId)) {
                    throw new BadRequestException("Hierarchy contains a cycle.");
                }

                current = supervisorId;
            }
        }
    }

    private void validateHierarchyRoleLevels(
            List<TeamHierarchyUpdateDTO> hierarchy,
            Map<Long, TeamMember> membersById
    ) {
        for (TeamHierarchyUpdateDTO item : hierarchy) {
            if (item.getSupervisorId() == null) {
                continue;
            }

            TeamMember member = membersById.get(item.getMemberId());
            TeamMember supervisor = membersById.get(item.getSupervisorId());

            teamHierarchyValidator.validateSupervisorRoleLevel(member, supervisor);
        }
    }

    private void validateMemberHierarchyAfterUpdate(Team team, TeamMember member) {
        if (member.getSupervisor() != null) {
            teamHierarchyValidator.validateSupervisor(member, member.getSupervisor());
        }

        for (TeamMember child : team.getMembers()) {
            if (child.getSupervisor() != null
                    && child.getSupervisor().getId().equals(member.getId())) {
                teamHierarchyValidator.validateSupervisorRoleLevel(child, member);
            }
        }
    }

    private boolean wouldCreateCycle(TeamMember member, TeamMember candidateSupervisor) {
        TeamMember current = candidateSupervisor;

        while (current != null) {
            if (current.getId() != null && current.getId().equals(member.getId())) {
                return true;
            }

            current = current.getSupervisor();
        }

        return false;
    }
}