package com.st2i.projectsmicroservice.dto.project;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjectCreateDTO {

    @Size(max = 150)
    private String name;

    private String description;

    private LocalDate startDate;

    private LocalDate endDate;

    @Positive
    private BigDecimal budget;

    private String clientName;
}