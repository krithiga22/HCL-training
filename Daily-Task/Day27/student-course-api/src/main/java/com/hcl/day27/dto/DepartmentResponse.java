package com.hcl.day27.dto;

import com.hcl.day27.entity.Department;

public record DepartmentResponse(
        Long id,
        String code,
        String name
) {
    public static DepartmentResponse from(Department department) {
        return new DepartmentResponse(
                department.getId(),
                department.getCode(),
                department.getName()
        );
    }
}

