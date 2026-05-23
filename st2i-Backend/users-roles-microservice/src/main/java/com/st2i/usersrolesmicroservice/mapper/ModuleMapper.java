package com.st2i.usersrolesmicroservice.mapper;

import com.st2i.usersrolesmicroservice.DTO.moduleDTO.ModuleRequestDTO;
import com.st2i.usersrolesmicroservice.DTO.moduleDTO.ModuleResponseDTO;
import com.st2i.usersrolesmicroservice.entity.Module;

public class ModuleMapper {


    public static Module toEntity(ModuleRequestDTO dto) {
        Module module = new Module();
        module.setName(dto.getName());
        return module;
    }


    public static ModuleResponseDTO toResponseDTO(Module module) {
        ModuleResponseDTO dto = new ModuleResponseDTO();
        dto.setId(module.getId());
        dto.setName(module.getName());
        return dto;
    }
}