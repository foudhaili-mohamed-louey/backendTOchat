package com.st2i.departmentmicroservice.dto.Department;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DepartmentSearchCriteria {

    private String name;
    private String code;
    private String localisation;
    private Boolean isActive;
    private String type;
}