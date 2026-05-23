package com.st2i.departmentmicroservice.service.Department;

import com.st2i.departmentmicroservice.dto.Department.CreateDepartmentRequestDTO;
import com.st2i.departmentmicroservice.dto.Department.DepartmentResponseDTO;
import com.st2i.departmentmicroservice.dto.Department.DepartmentSearchCriteria;
import com.st2i.departmentmicroservice.dto.Department.DepartmentUserResponseDTO;
import com.st2i.departmentmicroservice.dto.Department.UpdateDepartmentDTO;
import com.st2i.departmentmicroservice.dto.feign.UserMapperResponseDTO;
import com.st2i.departmentmicroservice.entity.Department;
import com.st2i.departmentmicroservice.entity.DepartmentType;
import com.st2i.departmentmicroservice.exception.*;
import com.st2i.departmentmicroservice.feign.ProjectClient;
import com.st2i.departmentmicroservice.feign.UserMapperClient;
import com.st2i.departmentmicroservice.mapper.Department.DepartmentMapper;
import com.st2i.departmentmicroservice.repository.DepartmentRepository;
import com.st2i.departmentmicroservice.specification.DepartmentSpecification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class DepartmentServiceImpl implements DepartmentService {

    private final DepartmentRepository repository;
    private final DepartmentMapper mapper;
    private final UserMapperClient userMapperClient;
    private final ProjectClient projectClient;

    // CREATE
    @Override
    @Transactional
    public DepartmentResponseDTO createDepartment(CreateDepartmentRequestDTO dto) {
        if (repository.existsByCode(dto.getCode())) {
            throw new DepartmentCodeAlreadyExistsException(dto.getCode());
        }
        return mapper.toDTO(repository.save(mapper.toEntity(dto)));
    }

    // GET BY ID includes Feign users
    @Override
    public DepartmentResponseDTO getById(Long id) {
        Department department = findOrThrow(id);
        List<UserMapperResponseDTO> users = getUsersForDepartment(id);
        return mapper.toDTO(department, users);
    }

    // GET ALL lightweight, no Feign -> avoids N+1
    @Override
    public List<DepartmentResponseDTO> getAll() {
        return repository.findAll()
                .stream()
                .map(mapper::toDTO)
                .toList();
    }

    // GET ACTIVE for user assignment dropdowns
    @Override
    public List<DepartmentResponseDTO> getActiveDepartments() {
        return repository.findByActiveTrue()
                .stream()
                .map(mapper::toDTO)
                .toList();
    }

    // GET BY CODE includes Feign users
    @Override
    public DepartmentResponseDTO getByCode(String code) {
        Department department = repository.findByCode(code)
                .orElseThrow(() -> new DepartmentNotFoundException(code));

        List<UserMapperResponseDTO> users = getUsersForDepartment(department.getId());
        return mapper.toDTO(department, users);
    }

    // SEARCH paginated + filtered via Specification
    @Override
    public Page<DepartmentResponseDTO> searchDepartments(DepartmentSearchCriteria criteria, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("name").ascending());
        return repository.findAll(new DepartmentSpecification(criteria), pageable)
                .map(mapper::toDTO);
    }

    // UPDATE
    @Override
    @Transactional
    public DepartmentResponseDTO updateDepartment(Long id, UpdateDepartmentDTO dto) {
        Department existing = findOrThrow(id);
        mapper.updateEntity(dto, existing);
        return mapper.toDTO(repository.save(existing));
    }

    // ACTIVATE / DEACTIVATE
    @Override
    @Transactional
    public void activateDepartment(Long id) {
        Department d = findOrThrow(id);
        if (d.isActive()) {
            throw new DepartmentAlreadyActiveException(id);
        }
        d.setActive(true);
        repository.save(d);
    }

    @Override
    @Transactional
    public void deactivateDepartment(Long id) {
        Department d = findOrThrow(id);

        if (!d.isActive()) {
            throw new DepartmentAlreadyInactiveException(id);
        }

        if (isDepartmentLinkedToBlockingProject(id)) {
            throw new DepartmentAssignedToActiveProjectException(id);
        }

        d.setActive(false);
        repository.save(d);
    }

    private boolean isDepartmentLinkedToBlockingProject(Long departmentId) {
        try {
            Boolean blocked = projectClient.isDepartmentDeactivationBlocked(departmentId);
            return Boolean.TRUE.equals(blocked);
        } catch (Exception e) {
            log.warn(
                    "DepartmentService - Could not verify project assignments for department {}: {}",
                    departmentId,
                    e.getMessage()
            );

            throw new IllegalStateException(
                    "Cannot deactivate this department because it is assigned to an active project in DRAFT, READY, RUNNING, or ON_HOLD status."
            );
        }
    }

    // GET OPERATIONAL
    @Override
    public List<DepartmentResponseDTO> getOperationalDepartments() {
        return repository.findByType(DepartmentType.OPERATIONAL)
                .stream()
                .map(mapper::toDTO)
                .toList();
    }

    // GET ACTIVE OPERATIONAL
    @Override
    public List<DepartmentResponseDTO> getActiveOperationalDepartments() {
        return repository.findByTypeAndActiveTrue(DepartmentType.OPERATIONAL)
                .stream()
                .map(mapper::toDTO)
                .toList();
    }

    @Override
    public List<DepartmentResponseDTO> getDepartmentsByIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }

        return repository.findAllById(ids)
                .stream()
                .map(mapper::toDTO)
                .toList();
    }

    // NEW: batch resolve keycloak userIds -> departmentIds
    @Override
    public List<DepartmentUserResponseDTO> getDepartmentsByUserIds(List<String> keycloakUserIds) {
        if (keycloakUserIds == null || keycloakUserIds.isEmpty()) {
            return List.of();
        }

        List<UserMapperResponseDTO> users = getUsersByIds(keycloakUserIds);

        return users.stream()
                .map(user -> DepartmentUserResponseDTO.builder()
                        .keycloakUserId(user.getKeycloakId())
                        .departmentId(user.getDepartmentId())
                        .build())
                .toList();
    }

    // PRIVATE HELPERS
    private Department findOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new DepartmentNotFoundException(id));
    }

    // Used by getById / getByCode -> fetches all users of a department in one call
    private List<UserMapperResponseDTO> getUsersForDepartment(Long departmentId) {
        try {
            return userMapperClient.getUsersByDepartment(departmentId);
        } catch (Exception e) {
            log.warn("DepartmentService - Could not fetch users for department {}: {}", departmentId, e.getMessage());
            return Collections.emptyList();
        }
    }

    // Used when you already have a list of keycloak IDs -> batch fetch in one call
    private List<UserMapperResponseDTO> getUsersByIds(List<String> keycloakIds) {
        if (keycloakIds == null || keycloakIds.isEmpty()) {
            return Collections.emptyList();
        }

        try {
            return userMapperClient.getUsersByIds(keycloakIds);
        } catch (Exception e) {
            log.warn("DepartmentService - Could not batch-fetch users: {}", e.getMessage());
            return Collections.emptyList();
        }
    }
}