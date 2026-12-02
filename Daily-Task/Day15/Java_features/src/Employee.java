package Day15.Java_features.src;

public record Employee(int id, String name, double salary) {

    // Compact constructor
    public Employee {

        if (id <= 0) {
            throw new IllegalArgumentException("Invalid Employee ID");
        }

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be empty");
        }

        if (salary <= 0) {
            throw new IllegalArgumentException("Salary must be positive");
        }
    }

    // Custom method
    public double getAnnualSalary() {
        return salary * 12;
    }
}
