package com.st2i.departmentmicroservice.exception;

public class DepartmentAlreadyActiveException extends RuntimeException {
    public DepartmentAlreadyActiveException(Long id) {
        super("Department with id " + id + " is already active");
    }
}