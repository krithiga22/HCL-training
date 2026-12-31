package com.example.assignment10;

/**
 * Simulates sending emails using console output.
 * Single responsibility: email notification only.
 */
public class EmailService {

    public void sendWelcomeEmail(String name, String email) {
        System.out.println("Email sent to " + email + ": Welcome, " + name + "!");
    }
}

