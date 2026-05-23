package com.st2i.usersrolesmicroservice.DTO.moduleDTO;


import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ModuleRequestDTO {

    @NotBlank
    private String name;
}