package com.st2i.usersrolesmicroservice.DTO.userDTO;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserPrioritizedSearchRequest {

    private UserSearchCriteria criteria;

    private List<String> priorityUserIds;
}