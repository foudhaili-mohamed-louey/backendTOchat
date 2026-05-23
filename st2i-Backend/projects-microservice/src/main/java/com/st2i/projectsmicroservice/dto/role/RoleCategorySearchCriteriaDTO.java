package com.st2i.projectsmicroservice.dto.role;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoleCategorySearchCriteriaDTO {

    private String keyword;

    private Boolean active;
}