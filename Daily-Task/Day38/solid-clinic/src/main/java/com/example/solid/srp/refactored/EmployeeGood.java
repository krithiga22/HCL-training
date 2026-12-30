package com.example.solid.srp.refactored;

/**
 * SRP REFACTORED:
 * Each class has only ONE responsibility (one reason to change).
 */
public class EmployeeGood {

    public record Employee(String name, double baseSalary) {
    }

    public static class SalaryCalculator {
        public double calculate(Employee employee) {
            return employee.baseSalary() + (employee.baseSalary() * 0.20);
        }
    }

    public static class EmployeeRepository {
        public void save(Employee employee) {
            System.out.println("Saving employee to DB: " + employee.name());
        }
    }

    public static class EmployeeReportGenerator {
        public String generate(Employee employee, double totalSalary) {
            return "Employee Report -> Name: " + employee.name() + ", Salary: " + totalSalary;
        }
    }
}
