package com.st2i.projectsmicroservice.client;

import com.st2i.projectsmicroservice.config.OpenFeignConfig;
import com.st2i.projectsmicroservice.dto.external.UserDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@FeignClient(
        name = "users-roles-service",
        configuration = OpenFeignConfig.class
)
public interface UserClient {

    @GetMapping("/api/users/mapper/by-department/{departmentId}")
    List<UserDTO> getUsersByDepartment(@PathVariable Long departmentId);

    @PostMapping("/api/users/batch")
    List<UserDTO> getUsersByIds(@RequestBody List<String> userIds);

    @GetMapping("/api/users/mapper/keycloak/{keycloakId}")
    UserDTO getUserByKeycloakId(@PathVariable String keycloakId);
}