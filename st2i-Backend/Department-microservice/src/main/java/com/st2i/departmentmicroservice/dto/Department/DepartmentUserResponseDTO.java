package com.st2i.departmentmicroservice.dto.Department;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DepartmentUserResponseDTO {

    private Long departmentId;
    private String keycloakUserId;
}