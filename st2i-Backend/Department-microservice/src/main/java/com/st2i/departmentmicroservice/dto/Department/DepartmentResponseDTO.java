package com.st2i.departmentmicroservice.dto.Department;

import com.st2i.departmentmicroservice.dto.feign.UserMapperResponseDTO;
import com.st2i.departmentmicroservice.entity.DepartmentType;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DepartmentResponseDTO {

    private Long          id;
    private String        name;
    private String        code;
    private String        description;
    private String        location;
    private String        phoneNumber;
    private String        email;
    private DepartmentType type;
    private boolean       active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<UserMapperResponseDTO> users;
}