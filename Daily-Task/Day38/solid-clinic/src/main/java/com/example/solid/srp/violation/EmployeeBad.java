package com.example.solid.srp.violation;

/**
 * SRP VIOLATION:
 * One class has THREE unrelated reasons to change:
 * 1. Salary calculation rules change
 * 2. Database saving logic changes
 * 3. Report formatting changes
 */
public class EmployeeBad {

    private final String name;
    private final double baseSalary;

    public EmployeeBad(String name, double baseSalary) {
        this.name = name;
        this.baseSalary = baseSalary;
    }

    public double calculateSalary() {
        return baseSalary + (baseSalary * 0.20); // HR/payroll rule
    }

    public void saveToDatabase() {
        System.out.println("Saving employee to DB: " + name); // Persistence logic
    }

    public String generateReport() {
        return "Employee Report -> Name: " + name + ", Salary: " + calculateSalary(); // Reporting logic
    }
}
