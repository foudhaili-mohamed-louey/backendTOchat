package com.st2i.usersrolesmicroservice.DTO.userDTO;

import lombok.*;
import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserSearchCriteria {
    private String username;
    private String firstName;
    private String lastName;
    private String cin;
    private String sex;
    private String profession;
    private Long roleMetadataId;
    private Boolean isActive;
    private Boolean emailVerified;
    private Long departmentId;
    private List<Long> departmentIds;
    private LocalDate hireDateFrom;
    private LocalDate hireDateTo;
}