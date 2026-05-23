package com.st2i.projectsmicroservice.service.role;

import com.st2i.projectsmicroservice.dto.role.*;
import org.springframework.data.domain.Page;

public interface RoleCategoryService {

    RoleCategoryResponseDTO create(RoleCategoryCreateDTO dto);

    RoleCategoryResponseDTO update(Long id, RoleCategoryUpdateDTO dto);

    RoleCategoryResponseDTO getById(Long id);

    Page<RoleCategoryResponseDTO> getAll(int page, int size);

    Page<RoleCategoryResponseDTO> search(RoleCategorySearchCriteriaDTO criteria, int page, int size);

    void delete(Long id);
}