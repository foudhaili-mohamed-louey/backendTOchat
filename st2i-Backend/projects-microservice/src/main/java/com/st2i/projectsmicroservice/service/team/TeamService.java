package com.st2i.projectsmicroservice.service.team;

import com.st2i.projectsmicroservice.dto.team.*;
import org.springframework.data.domain.Page;

import java.util.List;

public interface TeamService {

    TeamResponseDTO create(TeamCreateDTO dto);

    TeamResponseDTO update(Long id, TeamUpdateDTO dto);

    TeamResponseDTO getById(Long id);

    Page<TeamResponseDTO> getAll(int page, int size);

    Page<TeamResponseDTO> search(TeamSearchCriteriaDTO criteria, int page, int size);

    void delete(Long id);

    TeamResponseDTO addMember(Long teamId, TeamMemberCreateDTO dto);

    TeamResponseDTO updateMember(Long teamId, Long memberId, TeamMemberUpdateDTO dto);

    TeamResponseDTO removeMember(Long teamId, Long memberId);
    TeamResponseDTO saveHierarchy(Long teamId, List<TeamHierarchyUpdateDTO> hierarchy);
    List<TeamMemberResponseDTO> getValidSupervisors(Long teamId, Long memberId);
}