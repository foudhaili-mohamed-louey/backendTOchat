package com.st2i.st2isharedrbac.annotation;


import com.st2i.st2isharedrbac.core.PermissionAction;

import java.lang.annotation.*;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequirePermission {

    String module();

    PermissionAction action();
}
