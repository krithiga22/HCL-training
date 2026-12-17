package com.hcl.day27.dto;

import com.hcl.day27.entity.Student;

import java.util.Comparator;
import java.util.List;

public record StudentResponse(
        Long id,
        String name,
        String email,
        Long departmentId,
        String departmentCode,
        String departmentName,
        List<CourseResponse> courses
) {
    public static StudentResponse from(Student student) {
        List<CourseResponse> enrolledCourses = student.getCourses().stream()
                .map(CourseResponse::from)
                .sorted(Comparator.comparing(CourseResponse::code))
                .toList();

        return new StudentResponse(
                student.getId(),
                student.getName(),
                student.getEmail(),
                student.getDepartment().getId(),
                student.getDepartment().getCode(),
                student.getDepartment().getName(),
                enrolledCourses
        );
    }
}
