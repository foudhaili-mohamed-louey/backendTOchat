package com.st2i.st2isharedrbac.core;


import com.st2i.st2isharedrbac.client.RbacClient;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class RbacAuthorizationClientServiceImpl implements RbacAuthorizationClientService {

    private final RbacClient rbacClient;

    @Override
    public void checkPermission(String moduleName, PermissionAction action) {
        rbacClient.checkPermission(moduleName, action);
    }
}