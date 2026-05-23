package com.st2i.projectsmicroservice.dto.external;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DepartmentUserResponseDTO {

    private String keycloakUserId;

    private Long departmentId;
}