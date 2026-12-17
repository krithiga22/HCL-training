package com.example.studentmanagement.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;

@Schema(description = "Request payload for partially updating a student (only supplied fields are validated and updated)")
public class StudentPatchRequest {

    @Schema(description = "Updated full name of the student (optional)", example = "Ananya R Sharma")
    @Pattern(regexp = ".*\\S.*", message = "Name must not be blank")
    private String name;

    @Schema(description = "Updated email address of the student (optional)", example = "ananya.new@example.com")
    @Pattern(regexp = ".*\\S.*", message = "Email must not be blank")
    @Email(message = "Email must be valid")
    private String email;

    @Schema(description = "Updated academic department (optional)", example = "Information Technology")
    @Pattern(regexp = ".*\\S.*", message = "Department must not be blank")
    private String department;

    @Schema(description = "Updated age in years (optional, minimum 1)", example = "22")
    @Min(value = 1, message = "Age must be at least 1")
    private Integer age;

    public StudentPatchRequest() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }
}
