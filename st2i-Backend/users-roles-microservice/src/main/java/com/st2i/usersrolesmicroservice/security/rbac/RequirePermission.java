package com.st2i.usersrolesmicroservice.security.rbac;

import com.st2i.usersrolesmicroservice.entity.PermissionAction;

import java.lang.annotation.*;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequirePermission {

    String module();

    PermissionAction action();
}