package com.st2i.departmentmicroservice.mapper.Department;

import com.st2i.departmentmicroservice.dto.Department.CreateDepartmentRequestDTO;
import com.st2i.departmentmicroservice.dto.Department.DepartmentResponseDTO;
import com.st2i.departmentmicroservice.dto.Department.UpdateDepartmentDTO;
import com.st2i.departmentmicroservice.dto.feign.UserMapperResponseDTO;
import com.st2i.departmentmicroservice.entity.Department;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DepartmentMapper {

    public Department toEntity(CreateDepartmentRequestDTO dto) {
        return Department.builder()
                .name(dto.getName())
                .code(dto.getCode())
                .description(dto.getDescription())
                .location(dto.getLocation())
                .phoneNumber(dto.getPhoneNumber())
                .email(dto.getEmail())
                .type(dto.getType())
                .active(true)
                .build();
    }

    // lightweight — no users (used for getAll, searchByName, lists)
    public DepartmentResponseDTO toDTO(Department d) {
        return toDTO(d, null);
    }

    // full — with users fetched via Feign (used for getById)
    public DepartmentResponseDTO toDTO(Department d, List<UserMapperResponseDTO> users) {
        return DepartmentResponseDTO.builder()
                .id(d.getId())
                .name(d.getName())
                .code(d.getCode())
                .description(d.getDescription())
                .location(d.getLocation())
                .phoneNumber(d.getPhoneNumber())
                .email(d.getEmail())
                .type(d.getType())
                .active(d.isActive())
                .createdAt(d.getCreatedAt())
                .updatedAt(d.getUpdatedAt())
                .users(users) // null in list endpoints — populated only in getById
                .build();
    }

    public void updateEntity(UpdateDepartmentDTO dto, Department d) {
        if (dto.getName()        != null) d.setName(dto.getName());
        if (dto.getDescription() != null) d.setDescription(dto.getDescription());
        if (dto.getLocation()    != null) d.setLocation(dto.getLocation());
        if (dto.getPhoneNumber() != null) d.setPhoneNumber(dto.getPhoneNumber());
        if (dto.getEmail()       != null) d.setEmail(dto.getEmail());
    }
}