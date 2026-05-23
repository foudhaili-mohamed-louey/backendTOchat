package com.st2i.st2isharedrbac.client;

import com.st2i.st2isharedrbac.core.PermissionAction;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(
        name = "${rbac.users-roles-service-name:users-roles-service}",
        contextId = "sharedRbacClient"
)
public interface RbacClient {

    @GetMapping("/api/rbac/check")
    Boolean checkPermission(
            @RequestParam("moduleName") String moduleName,
            @RequestParam("action") PermissionAction action
    );
}