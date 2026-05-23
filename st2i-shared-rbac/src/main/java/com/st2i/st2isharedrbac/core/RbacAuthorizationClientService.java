package com.st2i.st2isharedrbac.core;


public interface RbacAuthorizationClientService {

    void checkPermission(String moduleName, PermissionAction action);
}
