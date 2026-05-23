package com.st2i.usersrolesmicroservice.service.Module;

import com.st2i.usersrolesmicroservice.DTO.moduleDTO.ModuleResponseDTO;
import com.st2i.usersrolesmicroservice.entity.Module;
import com.st2i.usersrolesmicroservice.mapper.ModuleMapper;
import com.st2i.usersrolesmicroservice.repository.ModuleRepository;
import com.st2i.usersrolesmicroservice.service.Permission.PermissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class ModuleServiceImpl implements ModuleService {

    private final ModuleRepository moduleRepository;
    private final PermissionService permissionService;

    @Override
    public ModuleResponseDTO createModule(String name) {

        if (moduleRepository.existsByName(name)) {
            throw new RuntimeException("Module already exists");
        }

        Module module = Module.builder()
                .name(name)
                .build();

        Module savedModule = moduleRepository.save(module);

        // 🔥 CREATE THE 4 STANDARD PERMISSIONS
        permissionService.createStandardPermissionsForModule(savedModule);

        return ModuleMapper.toResponseDTO(savedModule);
    }

    @Override
    public void deleteModule(Long id) {

        Module module = moduleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Module not found"));

        moduleRepository.delete(module);
    }

    @Override
    public ModuleResponseDTO updateModule(Long id, String newName) {

        Module module = moduleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Module not found"));

        if (moduleRepository.existsByName(newName)) {
            throw new RuntimeException("Module name already exists");
        }

        module.setName(newName);

        Module updatedModule = moduleRepository.save(module);

        return ModuleMapper.toResponseDTO(updatedModule);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ModuleResponseDTO> getModules() {

        return moduleRepository.findAll()
                .stream()
                .map(ModuleMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public ModuleResponseDTO getModuleByName(String name) {

        Module module = moduleRepository.findByName(name)
                .orElseThrow(() -> new RuntimeException("Module not found"));

        return ModuleMapper.toResponseDTO(module);
    }
}