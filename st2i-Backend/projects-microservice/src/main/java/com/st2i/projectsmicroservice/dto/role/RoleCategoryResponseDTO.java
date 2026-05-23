package com.st2i.projectsmicroservice.dto.role;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoleCategoryResponseDTO {

    private Long id;

    private String name;

    private String description;

    private String color;

    private Boolean active;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}