package com.st2i.usersrolesmicroservice.service.Role;

import com.st2i.usersrolesmicroservice.DTO.roleDTO.RoleRequestDTO;
import com.st2i.usersrolesmicroservice.DTO.roleDTO.RoleResponseDTO;
import com.st2i.usersrolesmicroservice.DTO.roleDTO.RoleSearchCriteria;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface RoleService {

    RoleResponseDTO createRole(RoleRequestDTO dto);

    void deleteRole(String name);

    RoleResponseDTO updateRole(String name, RoleRequestDTO dto);

    List<RoleResponseDTO> getRoles();

    RoleResponseDTO getRoleByName(String name);

    // returns only roles current user can manage (level < current user level)
    List<RoleResponseDTO> getManageableRoles();

    // paginated + backend filtered search
    Page<RoleResponseDTO> searchRoles(RoleSearchCriteria criteria, Pageable pageable);
}