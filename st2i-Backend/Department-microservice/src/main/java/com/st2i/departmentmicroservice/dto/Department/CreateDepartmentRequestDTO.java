package com.st2i.departmentmicroservice.dto.Department;

import com.st2i.departmentmicroservice.entity.DepartmentType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreateDepartmentRequestDTO {

    @NotBlank(message = "Name is required")
    private String name;

    @NotBlank(message = "Code is required")
    private String code;

    private String description;

    private String location;

    private String phoneNumber;

    @Email(message = "Invalid email format")
    private String email;

    @NotNull(message = "Department type is required")
    private DepartmentType type;
}