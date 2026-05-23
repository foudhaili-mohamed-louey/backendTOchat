package com.st2i.departmentmicroservice.exception;

public class DepartmentCodeAlreadyExistsException extends RuntimeException {
    public DepartmentCodeAlreadyExistsException(String code) {
        super("Department with code '" + code + "' already exists");
    }
}