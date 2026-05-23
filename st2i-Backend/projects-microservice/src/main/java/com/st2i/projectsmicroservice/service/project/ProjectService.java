package com.st2i.projectsmicroservice.service.project;

import com.st2i.projectsmicroservice.dto.project.*;
import org.springframework.data.domain.Page;

public interface ProjectService {

    ProjectResponseDTO create(ProjectCreateDTO dto);

    ProjectResponseDTO update(Long id, ProjectUpdateDTO dto);

    ProjectResponseDTO getById(Long id);

    Page<ProjectResponseDTO> getAll(int page, int size);

    Page<ProjectResponseDTO> search(ProjectSearchCriteriaDTO criteria, int page, int size);

    void delete(Long id);

    ProjectResponseDTO assignTeam(Long projectId, Long teamId);

    ProjectResponseDTO removeTeam(Long projectId);

    ProjectResponseDTO assignDepartment(Long projectId, Long departmentId, String assignedBy);

    ProjectResponseDTO removeDepartment(Long projectId, Long departmentId);

    ProjectResponseDTO changeStatus(Long projectId, ProjectStatusUpdateDTO dto);

    boolean isDepartmentDeactivationBlocked(Long departmentId);
}