package com.st2i.projectsmicroservice.dto.external;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DepartmentDTO {

    private Long id;

    private String name;

    private String code;

    private String type;

    private Boolean active;
}