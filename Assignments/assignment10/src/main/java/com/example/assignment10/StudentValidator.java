package com.example.assignment10;

/**
 * Validates student information before it is saved.
 * Single responsibility: input validation rules only.
 */
public class StudentValidator {

    public void validate(String name, String email) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Student name is required.");
        }
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("A valid student email is required.");
        }
    }
}

