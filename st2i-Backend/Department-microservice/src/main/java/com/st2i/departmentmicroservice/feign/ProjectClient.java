package com.st2i.departmentmicroservice.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "projects-microservice")
public interface ProjectClient {

    @GetMapping("/api/projects/internal/departments/{departmentId}/deactivation-blocked")
    Boolean isDepartmentDeactivationBlocked(@PathVariable("departmentId") Long departmentId);
}