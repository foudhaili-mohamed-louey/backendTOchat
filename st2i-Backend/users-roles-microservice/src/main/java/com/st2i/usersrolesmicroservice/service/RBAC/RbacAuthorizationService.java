package com.st2i.usersrolesmicroservice.service.RBAC;

import com.st2i.usersrolesmicroservice.entity.PermissionAction;

public interface RbacAuthorizationService {

    boolean hasPermission(String moduleName, PermissionAction action);

    void checkPermission(String moduleName, PermissionAction action);
}