package com.st2i.usersrolesmicroservice.service.Module;

import com.st2i.usersrolesmicroservice.DTO.moduleDTO.ModuleResponseDTO;

import java.util.List;

public interface ModuleService {

    ModuleResponseDTO createModule(String name);

    void deleteModule(Long id);

    ModuleResponseDTO updateModule(Long id, String newName);

    List<ModuleResponseDTO> getModules();

    ModuleResponseDTO getModuleByName(String name);
}