package com.st2i.usersrolesmicroservice.DTO.departmentDTO;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DepartmentResponseDTO {

    private Long   id;
    private String name;
    private String code;
    private String description;
    private String location;
    private String phoneNumber;
    private String email;
    private String type;
    private boolean active;
    // users list NOT included — we don't need it on this side
}