package com.st2i.departmentmicroservice.exception;

public class DepartmentNotFoundException extends RuntimeException {
    public DepartmentNotFoundException(Long id) {
        super("Department not found with id: " + id);
    }
    public DepartmentNotFoundException(String code) {
        super("Department not found with code: " + code);
    }
}