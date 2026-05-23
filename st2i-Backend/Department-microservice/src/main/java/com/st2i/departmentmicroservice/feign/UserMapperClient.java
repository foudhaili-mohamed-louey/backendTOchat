package com.st2i.departmentmicroservice.feign;

import com.st2i.departmentmicroservice.dto.feign.UserMapperResponseDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@FeignClient(name = "users-roles-service")
public interface UserMapperClient {

    // existing — get all users belonging to a specific department
    @GetMapping("/api/users/mapper/by-department/{departmentId}")
    List<UserMapperResponseDTO> getUsersByDepartment(@PathVariable("departmentId") Long departmentId);

    // batch fetch by keycloak IDs — matches POST /api/users/batch in UserController
    @PostMapping("/api/users/batch")
    List<UserMapperResponseDTO> getUsersByIds(@RequestBody List<String> keycloakIds);
}