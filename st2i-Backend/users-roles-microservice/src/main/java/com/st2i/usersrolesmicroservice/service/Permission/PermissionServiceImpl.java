package com.st2i.usersrolesmicroservice.service.Permission;

import com.st2i.usersrolesmicroservice.DTO.permissionDTO.PermissionResponseDTO;
import com.st2i.usersrolesmicroservice.entity.Module;
import com.st2i.usersrolesmicroservice.entity.Permission;
import com.st2i.usersrolesmicroservice.entity.PermissionAction;
import com.st2i.usersrolesmicroservice.mapper.PermissionMapper;
import com.st2i.usersrolesmicroservice.repository.ModuleRepository;
import com.st2i.usersrolesmicroservice.repository.PermissionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class PermissionServiceImpl implements PermissionService {

    private final PermissionRepository permissionRepository;
    private final ModuleRepository moduleRepository;

    @Override
    public PermissionResponseDTO createPermission(PermissionAction action, Long moduleId) {

        Module module = moduleRepository.findById(moduleId)
                .orElseThrow(() -> new RuntimeException("Module not found"));

        if (permissionRepository.findByModuleIdAndAction(moduleId, action).isPresent()) {
            throw new RuntimeException("Permission " + action + " already exists for this module");
        }

        Permission permission = Permission.builder()
                .action(action)
                .module(module)
                .build();

        Permission savedPermission = permissionRepository.save(permission);

        return PermissionMapper.toResponseDTO(savedPermission);
    }

    @Override
    public PermissionResponseDTO updatePermission(Long id, PermissionAction newAction, Long moduleId) {

        Permission permission = permissionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Permission not found"));

        Module module = moduleRepository.findById(moduleId)
                .orElseThrow(() -> new RuntimeException("Module not found"));

        if (permissionRepository.findByModuleIdAndAction(moduleId, newAction)
                .filter(p -> !p.getId().equals(id))
                .isPresent()) {
            throw new RuntimeException("Permission " + newAction + " already exists for this module");
        }

        permission.setAction(newAction);
        permission.setModule(module);

        Permission updatedPermission = permissionRepository.save(permission);

        return PermissionMapper.toResponseDTO(updatedPermission);
    }

    @Override
    public void deletePermission(Long id) {

        Permission permission = permissionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Permission not found"));

        permissionRepository.delete(permission);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PermissionResponseDTO> getAllPermissions() {

        return permissionRepository.findAll()
                .stream()
                .map(PermissionMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PermissionResponseDTO> getPermissionsByModule(Long moduleId) {

        return permissionRepository.findByModuleId(moduleId)
                .stream()
                .map(PermissionMapper::toResponseDTO)
                .collect(Collectors.toList());
    }


    @Override
    public void createStandardPermissionsForModule(Module module) {

        for (PermissionAction action : PermissionAction.values()) {

            if (permissionRepository.findByModuleIdAndAction(module.getId(), action).isEmpty()) {

                Permission permission = Permission.builder()
                        .action(action)
                        .module(module)
                        .build();

                permissionRepository.save(permission);
            }
        }
    }
}