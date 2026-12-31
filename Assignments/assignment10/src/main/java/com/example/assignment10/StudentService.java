package com.example.assignment10;

import java.util.ArrayList;
import java.util.List;

/**
 * REFACTORED StudentService (Follows SRP):
 * Coordinates StudentValidator, StudentRepository, and EmailService
 * instead of doing validation, storage, and email sending itself.
 *
 * Also contains ViolatingStudentService below so both versions can be
 * compared and run without adding extra files.
 */
public class StudentService {

    private final StudentValidator validator;
    private final StudentRepository repository;
    private final EmailService emailService;

    public StudentService(
            StudentValidator validator,
            StudentRepository repository,
            EmailService emailService) {
        this.validator = validator;
        this.repository = repository;
        this.emailService = emailService;
    }

    public void registerStudent(String name, String email) {
        validator.validate(name, email);
        repository.save(name, email);
        emailService.sendWelcomeEmail(name, email);
    }

    public List<String> getAllStudents() {
        return repository.findAll();
    }

    /**
     * ORIGINAL SRP VIOLATION (Before Refactoring):
     * This single class has THREE separate responsibilities (reasons to change):
     * 1. Validation rules
     * 2. In-memory data storage
     * 3. Sending welcome emails
     *
     * If any one rule changes (for example, changing email wording or validation),
     * we have to edit the same class, risking bugs in the other responsibilities.
     */
    static class ViolatingStudentService {
        private final List<String> students = new ArrayList<>();

        public void registerStudent(String name, String email) {
            // Responsibility 1: Validation
            if (name == null || name.isBlank()) {
                throw new IllegalArgumentException("Student name is required.");
            }
            if (email == null || !email.contains("@")) {
                throw new IllegalArgumentException("A valid student email is required.");
            }

            // Responsibility 2: Storage
            students.add(name.trim() + " <" + email.trim() + ">");

            // Responsibility 3: Email notification
            System.out.println("Email sent to " + email + ": Welcome, " + name + "!");
        }

        public List<String> getAllStudents() {
            return students;
        }
    }
}

