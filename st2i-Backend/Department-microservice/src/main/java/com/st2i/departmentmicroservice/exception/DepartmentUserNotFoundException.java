package com.st2i.departmentmicroservice.exception;

public class DepartmentUserNotFoundException extends RuntimeException {
    public DepartmentUserNotFoundException(String keycloakUserId) {
        super("No assignment found for user: " + keycloakUserId);
    }
}