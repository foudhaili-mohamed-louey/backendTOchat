package com.st2i.usersrolesmicroservice.security.rbac;

import com.st2i.usersrolesmicroservice.service.RBAC.RbacAuthorizationService;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

@Aspect
@Component
@RequiredArgsConstructor
public class RequirePermissionAspect {

    private final RbacAuthorizationService rbacAuthorizationService;

    @Before("@annotation(requirePermission)")
    public void checkPermission(RequirePermission requirePermission) {
        rbacAuthorizationService.checkPermission(
                requirePermission.module(),
                requirePermission.action()
        );
    }
}