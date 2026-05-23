package com.st2i.st2isharedrbac.aspect;



import com.st2i.st2isharedrbac.annotation.RequirePermission;
import com.st2i.st2isharedrbac.core.RbacAuthorizationClientService;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;

@Aspect
@RequiredArgsConstructor
public class RequirePermissionAspect {

    private final RbacAuthorizationClientService rbacAuthorizationClientService;

    @Before("@annotation(requirePermission)")
    public void checkPermission(RequirePermission requirePermission) {

        rbacAuthorizationClientService.checkPermission(
                requirePermission.module(),
                requirePermission.action()
        );
    }
}