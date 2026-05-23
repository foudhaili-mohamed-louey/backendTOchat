package com.st2i.projectsmicroservice.mapper.role;

import com.st2i.projectsmicroservice.dto.role.ProjectRoleCreateDTO;
import com.st2i.projectsmicroservice.dto.role.ProjectRoleResponseDTO;
import com.st2i.projectsmicroservice.dto.role.ProjectRoleUpdateDTO;
import com.st2i.projectsmicroservice.entity.role.ProjectRole;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ProjectRoleMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "roleCategory", ignore = true)
    ProjectRole toEntity(ProjectRoleCreateDTO dto);

    @Mapping(target = "roleCategoryId", source = "roleCategory.id")
    @Mapping(target = "roleCategoryName", source = "roleCategory.name")
    @Mapping(target = "roleCategoryColor", source = "roleCategory.color")
    @Mapping(target = "hierarchyLevel", source = "hierarchyLevel")
    @Mapping(target = "active", source = "active")
    @Mapping(target = "createdAt", source = "createdAt")
    @Mapping(target = "updatedAt", source = "updatedAt")
    ProjectRoleResponseDTO toResponse(ProjectRole projectRole);

    List<ProjectRoleResponseDTO> toResponseList(List<ProjectRole> roles);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "roleCategory", ignore = true)
    void updateEntityFromDto(ProjectRoleUpdateDTO dto, @MappingTarget ProjectRole projectRole);
}