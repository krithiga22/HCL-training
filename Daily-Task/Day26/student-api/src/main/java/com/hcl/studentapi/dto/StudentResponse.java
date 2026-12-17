package com.hcl.studentapi.dto;

import com.hcl.studentapi.entity.Student;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Student record returned by the API")
public record StudentResponse(
        @Schema(description = "Auto-generated student ID", example = "1") Long id,
        @Schema(description = "Full name of the student", example = "Ananya Sharma") String name,
        @Schema(description = "Student email address", example = "ananya.sharma@example.com") String email,
        @Schema(description = "Academic department code", example = "CSE") String department,
        @Schema(description = "Student age in years", example = "21") Integer age
) {
    public static StudentResponse from(Student student) {
        return new StudentResponse(
                student.getId(),
                student.getName(),
                student.getEmail(),
                student.getDepartment(),
                student.getAge()
        );
    }
}
