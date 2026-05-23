package com.st2i.departmentmicroservice.exception;

public class DepartmentAssignedToActiveProjectException extends RuntimeException {

    public DepartmentAssignedToActiveProjectException(Long departmentId) {
        super("Cannot deactivate department with id " + departmentId +
                " because it is assigned to a project in DRAFT, READY, RUNNING, or ON_HOLD status.");
    }
}