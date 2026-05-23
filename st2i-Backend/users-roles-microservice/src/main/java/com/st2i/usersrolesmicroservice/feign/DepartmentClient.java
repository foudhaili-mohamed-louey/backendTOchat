package com.st2i.usersrolesmicroservice.feign;

import com.st2i.usersrolesmicroservice.DTO.departmentDTO.DepartmentResponseDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@FeignClient(name = "department-microservice")
public interface DepartmentClient {

    @GetMapping("/api/departments/{id}")
    DepartmentResponseDTO getDepartmentById(@PathVariable("id") Long departmentId);

    @PostMapping("/api/departments/batch")
    List<DepartmentResponseDTO> getDepartmentsByIds(@RequestBody List<Long> ids);
}