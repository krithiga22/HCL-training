package com.example.assignment10;

/**
 * Demonstrates:
 * 1. Original SRP violation vs. Refactored StudentService
 * 2. Validation failure handling
 * 3. In-memory student storage & simulated email
 * 4. Strategy Pattern with Constructor Injection & Dependency Inversion
 */
public class Main {

    public static void main(String[] args) {
        System.out.println("=== 1A. SRP Violation (Single Class Doing Everything) ===");
        StudentService.ViolatingStudentService badService = new StudentService.ViolatingStudentService();
        badService.registerStudent("Arun", "arun@example.com");
        System.out.println("Stored (violation): " + badService.getAllStudents());

        System.out.println("\n=== 1B. SRP Refactored (Separated Responsibilities) ===");
        StudentValidator validator = new StudentValidator();
        StudentRepository repository = new StudentRepository();
        EmailService emailService = new EmailService();
        StudentService goodService = new StudentService(validator, repository, emailService);

        goodService.registerStudent("Ananya", "ananya@example.com");
        goodService.registerStudent("Karthik", "karthik@example.com");
        System.out.println("Stored (refactored): " + goodService.getAllStudents());

        System.out.println("\n=== 1C. Validation Check ===");
        try {
            goodService.registerStudent("Invalid User", "not-an-email");
        } catch (IllegalArgumentException ex) {
            System.out.println("Validation caught error: " + ex.getMessage());
        }

        System.out.println("\n=== 2 & 3. Strategy Pattern + Constructor Injection ===");
        double fee = 1000.0;

        // Pass PercentageDiscount via constructor (10% off 1000 = 900)
        DiscountService percentageService = new DiscountService(new PercentageDiscount(10));
        System.out.println("Original: " + fee + " | After 10% PercentageDiscount: " + percentageService.applyDiscount(fee));

        // Swap to FixedDiscount without editing DiscountService (150 off 1000 = 850)
        DiscountService fixedService = new DiscountService(new FixedDiscount(150));
        System.out.println("Original: " + fee + " | After 150 FixedDiscount: " + fixedService.applyDiscount(fee));
    }
}

