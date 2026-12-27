package com.example.studentmanagement.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Response payload representing a student record")
public class StudentResponse {

    @Schema(description = "Auto-generated student ID", example = "1")
    private Long id;

    @Schema(description = "Full name of the student", example = "Ananya Sharma")
    private String name;

    @Schema(description = "Email address of the student", example = "ananya.sharma@example.com")
    private String email;

    @Schema(description = "Academic department", example = "Computer Science")
    private String department;

    @Schema(description = "Age in years", example = "21")
    private Integer age;

    public StudentResponse() {
    }

    public StudentResponse(Long id, String name, String email, String department, Integer age) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.department = department;
        this.age = age;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getDepartment() {
        return department;
    }

    public Integer getAge() {
        return age;
    }
}
