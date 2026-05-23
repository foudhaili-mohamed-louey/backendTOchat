package com.st2i.departmentmicroservice.exception;

public class DepartmentAlreadyInactiveException extends RuntimeException {
    public DepartmentAlreadyInactiveException(Long id) {
        super("Department with id " + id + " is already inactive");
    }
}