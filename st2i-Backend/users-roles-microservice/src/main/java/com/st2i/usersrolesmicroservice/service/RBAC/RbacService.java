package com.st2i.usersrolesmicroservice.service.RBAC;

import com.st2i.usersrolesmicroservice.DTO.rbacDTO.CurrentUserPermissionsDTO;

public interface RbacService {

    CurrentUserPermissionsDTO getCurrentUserPermissions();
}