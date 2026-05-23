package com.st2i.projectsmicroservice.mapper.role;

import com.st2i.projectsmicroservice.dto.role.RoleCategoryCreateDTO;
import com.st2i.projectsmicroservice.dto.role.RoleCategoryResponseDTO;
import com.st2i.projectsmicroservice.dto.role.RoleCategoryUpdateDTO;
import com.st2i.projectsmicroservice.entity.role.RoleCategory;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring")
public interface RoleCategoryMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "active", ignore = true)
    RoleCategory toEntity(RoleCategoryCreateDTO dto);

    RoleCategoryResponseDTO toResponse(RoleCategory roleCategory);

    List<RoleCategoryResponseDTO> toResponseList(List<RoleCategory> categories);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "active", ignore = true)
    void updateEntityFromDto(RoleCategoryUpdateDTO dto, @MappingTarget RoleCategory roleCategory);
}