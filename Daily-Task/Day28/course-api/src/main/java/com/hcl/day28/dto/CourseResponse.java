package com.hcl.day28.dto;

import com.hcl.day28.entity.Course;

public record CourseResponse(
        Long id,
        String code,
        String title,
        Integer credits
) {
    public static CourseResponse from(Course course) {
        return new CourseResponse(
                course.getId(),
                course.getCode(),
                course.getTitle(),
                course.getCredits()
        );
    }
}
