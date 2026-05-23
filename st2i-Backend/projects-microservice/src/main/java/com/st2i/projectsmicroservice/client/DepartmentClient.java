package com.st2i.projectsmicroservice.client;

import com.st2i.projectsmicroservice.config.OpenFeignConfig;
import com.st2i.projectsmicroservice.dto.external.DepartmentDTO;
import com.st2i.projectsmicroservice.dto.external.DepartmentUserResponseDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@FeignClient(
        name = "department-microservice",
        configuration = OpenFeignConfig.class
)
public interface DepartmentClient {

    @GetMapping("/api/departments/operational")
    List<DepartmentDTO> getOperationalDepartments();

    @GetMapping("/api/departments/operational/active")
    List<DepartmentDTO> getActiveOperationalDepartments();

    @PostMapping("/api/departments/batch")
    List<DepartmentDTO> getDepartmentsByIds(@RequestBody List<Long> ids);

    @PostMapping("/api/departments/users/batch")
    List<DepartmentUserResponseDTO> getDepartmentsByUserIds(@RequestBody List<String> userIds);
}