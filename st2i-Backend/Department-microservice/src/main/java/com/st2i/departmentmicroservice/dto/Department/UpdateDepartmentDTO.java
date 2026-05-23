package com.st2i.departmentmicroservice.dto.Department;


import jakarta.validation.constraints.Email;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UpdateDepartmentDTO {



    private String name;

    private String description;

    private String location;

    private String phoneNumber;

    @Email(message = "Invalid email format")
    private String email;
}