package com.st2i.projectsmicroservice.service.role.impl;

import com.st2i.projectsmicroservice.dto.role.*;
import com.st2i.projectsmicroservice.entity.role.RoleCategory;
import com.st2i.projectsmicroservice.exception.BadRequestException;
import com.st2i.projectsmicroservice.exception.ResourceNotFoundException;
import com.st2i.projectsmicroservice.mapper.role.RoleCategoryMapper;
import com.st2i.projectsmicroservice.repository.role.ProjectRoleRepository;
import com.st2i.projectsmicroservice.repository.role.RoleCategoryRepository;
import com.st2i.projectsmicroservice.service.role.RoleCategoryService;
import com.st2i.projectsmicroservice.specification.role.RoleCategorySpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RoleCategoryServiceImpl implements RoleCategoryService {

    private final RoleCategoryRepository roleCategoryRepository;
    private final ProjectRoleRepository projectRoleRepository;
    private final RoleCategoryMapper roleCategoryMapper;

    @Override
    @Transactional
    public RoleCategoryResponseDTO create(RoleCategoryCreateDTO dto) {
        RoleCategory category = roleCategoryMapper.toEntity(dto);
        category.setActive(true);

        return roleCategoryMapper.toResponse(roleCategoryRepository.save(category));
    }

    @Override
    @Transactional
    public RoleCategoryResponseDTO update(Long id, RoleCategoryUpdateDTO dto) {
        RoleCategory category = findCategory(id);

        if (Boolean.FALSE.equals(category.getActive())) {
            throw new BadRequestException("Cannot update an inactive role category.");
        }

        roleCategoryMapper.updateEntityFromDto(dto, category);

        return roleCategoryMapper.toResponse(roleCategoryRepository.save(category));
    }

    @Override
    @Transactional(readOnly = true)
    public RoleCategoryResponseDTO getById(Long id) {
        return roleCategoryMapper.toResponse(findCategory(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<RoleCategoryResponseDTO> getAll(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

        RoleCategorySearchCriteriaDTO criteria = RoleCategorySearchCriteriaDTO.builder()
                .active(true)
                .build();

        return roleCategoryRepository
                .findAll(RoleCategorySpecification.withCriteria(criteria), pageable)
                .map(roleCategoryMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<RoleCategoryResponseDTO> search(RoleCategorySearchCriteriaDTO criteria, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

        if (criteria == null) {
            criteria = RoleCategorySearchCriteriaDTO.builder()
                    .active(true)
                    .build();
        }

        if (criteria.getActive() == null) {
            criteria.setActive(true);
        }

        return roleCategoryRepository
                .findAll(RoleCategorySpecification.withCriteria(criteria), pageable)
                .map(roleCategoryMapper::toResponse);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        RoleCategory category = findCategory(id);

        if (Boolean.FALSE.equals(category.getActive())) {
            return;
        }

        if (projectRoleRepository.existsByRoleCategoryIdAndActiveTrue(id)) {
            throw new BadRequestException(
                    "Cannot deactivate role category because active project roles are still using it."
            );
        }

        category.setActive(false);
        roleCategoryRepository.save(category);
    }

    private RoleCategory findCategory(Long id) {
        return roleCategoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Role category not found with id: " + id));
    }
}