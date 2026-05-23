package com.st2i.projectsmicroservice.mapper.team;

import com.st2i.projectsmicroservice.dto.team.TeamMemberResponseDTO;
import com.st2i.projectsmicroservice.entity.team.TeamMember;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface TeamMemberMapper {

    @Mapping(target = "supervisorId", source = "supervisor.id")
    @Mapping(target = "supervisorUserId", source = "supervisor.userId")

    @Mapping(target = "projectRoleId", source = "projectRole.id")
    @Mapping(target = "projectRoleName", source = "projectRole.name")

    @Mapping(target = "hierarchyLevel", source = "projectRole.hierarchyLevel")

    @Mapping(target = "roleCategoryName", source = "projectRole.roleCategory.name")
    @Mapping(target = "roleCategoryColor", source = "projectRole.roleCategory.color")

    TeamMemberResponseDTO toResponse(TeamMember member);

    List<TeamMemberResponseDTO> toResponseList(List<TeamMember> members);
}