package com.st2i.projectsmicroservice.mapper.team;

import com.st2i.projectsmicroservice.dto.team.TeamCreateDTO;
import com.st2i.projectsmicroservice.dto.team.TeamResponseDTO;
import com.st2i.projectsmicroservice.dto.team.TeamUpdateDTO;
import com.st2i.projectsmicroservice.entity.team.Team;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring", uses = TeamMemberMapper.class)
public interface TeamMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "project", ignore = true)
    @Mapping(target = "members", ignore = true)
    Team toEntity(TeamCreateDTO dto);

    @Mapping(target = "projectId", source = "project.id")
    @Mapping(target = "projectName", source = "project.name")
    TeamResponseDTO toResponse(Team team);

    List<TeamResponseDTO> toResponseList(List<Team> teams);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "project", ignore = true)
    @Mapping(target = "members", ignore = true)
    void updateEntityFromDto(TeamUpdateDTO dto, @MappingTarget Team team);
}