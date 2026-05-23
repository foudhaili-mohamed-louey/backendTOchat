package com.st2i.projectsmicroservice.controller.team;

import com.st2i.projectsmicroservice.dto.team.*;
import com.st2i.projectsmicroservice.service.team.TeamService;
import com.st2i.st2isharedrbac.annotation.RequirePermission;
import com.st2i.st2isharedrbac.core.PermissionAction;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/teams")
@RequiredArgsConstructor
public class TeamController {

    private static final String MODULE_NAME = "gestion des projets";

    private final TeamService teamService;

    @PostMapping
    @RequirePermission(module = MODULE_NAME, action = PermissionAction.CREATE)
    public ResponseEntity<TeamResponseDTO> create(@Valid @RequestBody TeamCreateDTO dto) {
        return ResponseEntity.ok(teamService.create(dto));
    }

    @PutMapping("/{id}")
    @RequirePermission(module = MODULE_NAME, action = PermissionAction.UPDATE)
    public ResponseEntity<TeamResponseDTO> update(
            @PathVariable Long id,
            @Valid @RequestBody TeamUpdateDTO dto
    ) {
        return ResponseEntity.ok(teamService.update(id, dto));
    }

    @GetMapping("/{id}")
    @RequirePermission(module = MODULE_NAME, action = PermissionAction.READ)
    public ResponseEntity<TeamResponseDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(teamService.getById(id));
    }

    @GetMapping
    @RequirePermission(module = MODULE_NAME, action = PermissionAction.READ)
    public ResponseEntity<Page<TeamResponseDTO>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "7") int size
    ) {
        return ResponseEntity.ok(teamService.getAll(page, size));
    }

    @PostMapping("/search")
    @RequirePermission(module = MODULE_NAME, action = PermissionAction.READ)
    public ResponseEntity<Page<TeamResponseDTO>> search(
            @RequestBody TeamSearchCriteriaDTO criteria,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "7") int size
    ) {
        return ResponseEntity.ok(teamService.search(criteria, page, size));
    }

    @DeleteMapping("/{id}")
    @RequirePermission(module = MODULE_NAME, action = PermissionAction.DELETE)
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        teamService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{teamId}/members")
    @RequirePermission(module = MODULE_NAME, action = PermissionAction.UPDATE)
    public ResponseEntity<TeamResponseDTO> addMember(
            @PathVariable Long teamId,
            @Valid @RequestBody TeamMemberCreateDTO dto
    ) {
        return ResponseEntity.ok(teamService.addMember(teamId, dto));
    }

    @PutMapping("/{teamId}/members/{memberId}")
    @RequirePermission(module = MODULE_NAME, action = PermissionAction.UPDATE)
    public ResponseEntity<TeamResponseDTO> updateMember(
            @PathVariable Long teamId,
            @PathVariable Long memberId,
            @Valid @RequestBody TeamMemberUpdateDTO dto
    ) {
        return ResponseEntity.ok(teamService.updateMember(teamId, memberId, dto));
    }

    @DeleteMapping("/{teamId}/members/{memberId}")
    @RequirePermission(module = MODULE_NAME, action = PermissionAction.UPDATE)
    public ResponseEntity<TeamResponseDTO> removeMember(
            @PathVariable Long teamId,
            @PathVariable Long memberId
    ) {
        return ResponseEntity.ok(teamService.removeMember(teamId, memberId));
    }

    @PutMapping("/{teamId}/hierarchy")
    @RequirePermission(module = MODULE_NAME, action = PermissionAction.UPDATE)
    public ResponseEntity<TeamResponseDTO> saveHierarchy(
            @PathVariable Long teamId,
            @RequestBody List<TeamHierarchyUpdateDTO> hierarchy
    ) {
        return ResponseEntity.ok(teamService.saveHierarchy(teamId, hierarchy));
    }

    @GetMapping("/{teamId}/members/{memberId}/valid-supervisors")
    @RequirePermission(module = MODULE_NAME, action = PermissionAction.READ)
    public ResponseEntity<List<TeamMemberResponseDTO>> getValidSupervisors(
            @PathVariable Long teamId,
            @PathVariable Long memberId
    ) {
        return ResponseEntity.ok(teamService.getValidSupervisors(teamId, memberId));
    }
}