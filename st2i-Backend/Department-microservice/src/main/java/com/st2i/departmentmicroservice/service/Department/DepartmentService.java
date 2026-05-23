package com.st2i.departmentmicroservice.service.Department;

import com.st2i.departmentmicroservice.dto.Department.*;
import org.springframework.data.domain.Page;

import java.util.List;

public interface DepartmentService {

    DepartmentResponseDTO createDepartment(CreateDepartmentRequestDTO dto);
    DepartmentResponseDTO getById(Long id);
    List<DepartmentResponseDTO> getAll();
    DepartmentResponseDTO getByCode(String code);
    DepartmentResponseDTO updateDepartment(Long id, UpdateDepartmentDTO dto);
    void activateDepartment(Long id);
    void deactivateDepartment(Long id);
    Page<DepartmentResponseDTO> searchDepartments(DepartmentSearchCriteria criteria, int page, int size);
    List<DepartmentResponseDTO> getActiveDepartments();
    List<DepartmentResponseDTO> getOperationalDepartments();
    List<DepartmentResponseDTO> getActiveOperationalDepartments();
    List<DepartmentResponseDTO> getDepartmentsByIds(List<Long> ids);
    List<DepartmentUserResponseDTO> getDepartmentsByUserIds(List<String> keycloakUserIds);
}