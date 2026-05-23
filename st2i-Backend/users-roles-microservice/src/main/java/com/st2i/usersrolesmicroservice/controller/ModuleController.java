package com.st2i.usersrolesmicroservice.controller;

import com.st2i.usersrolesmicroservice.DTO.moduleDTO.ModuleResponseDTO;
import com.st2i.usersrolesmicroservice.entity.PermissionAction;
import com.st2i.usersrolesmicroservice.security.rbac.RequirePermission;
import com.st2i.usersrolesmicroservice.service.Module.ModuleService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/modules")
@RequiredArgsConstructor
public class ModuleController {

    private static final String MODULE_NAME = "gestion des des modules";

    private final ModuleService moduleService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @RequirePermission(module = MODULE_NAME, action = PermissionAction.CREATE)
    public ModuleResponseDTO createModule(@RequestParam String name) {
        return moduleService.createModule(name);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @RequirePermission(module = MODULE_NAME, action = PermissionAction.DELETE)
    public void deleteModule(@PathVariable Long id) {
        moduleService.deleteModule(id);
    }

    @PutMapping("/{id}")
    @RequirePermission(module = MODULE_NAME, action = PermissionAction.UPDATE)
    public ModuleResponseDTO updateModule(
            @PathVariable Long id,
            @RequestParam String newName
    ) {
        return moduleService.updateModule(id, newName);
    }

    @GetMapping
    @RequirePermission(module = MODULE_NAME, action = PermissionAction.READ)
    public List<ModuleResponseDTO> getModules() {
        return moduleService.getModules();
    }

    @GetMapping("/name/{name}")
    @RequirePermission(module = MODULE_NAME, action = PermissionAction.READ)
    public ModuleResponseDTO getModuleByName(@PathVariable String name) {
        return moduleService.getModuleByName(name);
    }
}