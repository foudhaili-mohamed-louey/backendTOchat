package com.st2i.projectsmicroservice.mapper.project;

import com.st2i.projectsmicroservice.dto.project.ProjectCreateDTO;
import com.st2i.projectsmicroservice.dto.project.ProjectResponseDTO;
import com.st2i.projectsmicroservice.dto.project.ProjectUpdateDTO;
import com.st2i.projectsmicroservice.entity.project.Project;
import com.st2i.projectsmicroservice.entity.project.ProjectDepartment;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ProjectMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "team", ignore = true)
    @Mapping(target = "departments", ignore = true)
    Project toEntity(ProjectCreateDTO dto);

    @Mapping(target = "teamId", source = "team.id")
    @Mapping(target = "teamName", source = "team.name")
    @Mapping(target = "departmentIds", expression = "java(mapDepartmentIds(project))")
    ProjectResponseDTO toResponse(Project project);

    List<ProjectResponseDTO> toResponseList(List<Project> projects);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "team", ignore = true)
    @Mapping(target = "departments", ignore = true)
    void updateEntityFromDto(ProjectUpdateDTO dto, @MappingTarget Project project);

    default List<Long> mapDepartmentIds(Project project) {
        if (project.getDepartments() == null) {
            return List.of();
        }

        return project.getDepartments()
                .stream()
                .map(ProjectDepartment::getDepartmentId)
                .toList();
    }
}