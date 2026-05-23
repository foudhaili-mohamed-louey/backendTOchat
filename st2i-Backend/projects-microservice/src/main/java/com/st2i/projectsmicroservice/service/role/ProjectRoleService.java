package com.st2i.projectsmicroservice.service.role;

import com.st2i.projectsmicroservice.dto.role.*;
import org.springframework.data.domain.Page;

public interface ProjectRoleService {

    ProjectRoleResponseDTO create(ProjectRoleCreateDTO dto);

    ProjectRoleResponseDTO update(Long id, ProjectRoleUpdateDTO dto);

    ProjectRoleResponseDTO getById(Long id);

    Page<ProjectRoleResponseDTO> getAll(int page, int size);

    Page<ProjectRoleResponseDTO> search(ProjectRoleSearchCriteriaDTO criteria, int page, int size);

    void delete(Long id);
}