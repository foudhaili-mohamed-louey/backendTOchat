package com.st2i.departmentmicroservice.repository;

import com.st2i.departmentmicroservice.entity.Department;
import com.st2i.departmentmicroservice.entity.DepartmentType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface DepartmentRepository extends JpaRepository<Department, Long>,
        JpaSpecificationExecutor<Department> {

    Optional<Department> findByCode(String code);
    boolean existsByCode(String code);
    List<Department> findByActiveTrue();
    List<Department> findByType(DepartmentType type);
    List<Department> findByTypeAndActiveTrue(DepartmentType type);
}