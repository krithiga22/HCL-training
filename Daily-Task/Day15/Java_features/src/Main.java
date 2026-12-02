package Day15.Java_features.src;
import java.util.*;
import java.util.concurrent.*;

public class Main {

    // Pattern matching with switch
    public static double calculatePaymentFee(Payment payment) {

        return switch (payment) {

            case Card c when c.amount() > 20000 -> 100;

            case Card c -> 20;

            case Upi u -> 5;

            case Cash c -> 0;
        };
    }

    // Record patterns + switch + guards
    public static String classifyStudent(Object obj) {

        return switch (obj) {

            case Student(int id, String name, int age, double cgpa)
                when cgpa >= 9 -> name + " - Excellent";

            case Student(int id, String name, int age, double cgpa)
                when cgpa >= 8 -> name + " - Good";

            case Student(int id, String name, int age, double cgpa)
                -> name + " - Average";

            default -> "Invalid student";
        };
    }

    // Pattern matching with instanceof
    public static void checkObject(Object obj) {

        if (obj instanceof String str && !str.isBlank()) {

            System.out.println("String value: " + str);

            System.out.println("Length: " + str.length());
        }
        else {

            System.out.println("Object is not a valid String");
        }
    }

    // Switch expression
    public static String getDepartment(int code) {

        return switch (code) {

            case 1 -> "Information Technology";

            case 2 -> "Computer Science";

            case 3 -> "Electronics";

            default -> "Unknown Department";
        };
    }

    // Text block
    public static void displaySQLQuery() {

        String department = "IT";

        String query = """
                SELECT student_name, cgpa
                FROM students
                WHERE department = '%s'
                AND cgpa >= 8
                ORDER BY cgpa DESC
                """.formatted(department);

        System.out.println(query);
    }

    // Record patterns for Student
    public static void displayStudent(Object obj) {

        if (obj instanceof Student(int id, String name, int age, double cgpa)) {
            System.out.println("ID: " + id + ", Name: " + name + ", Age: " + age + ", CGPA: " + cgpa);
        }
    }

    // Virtual threads
    public static void executeVirtualThreads() {

        try (var executor =
                Executors.newVirtualThreadPerTaskExecutor()) {

            for (int i = 1; i <= 5; i++) {

                int taskId = i;

                executor.submit(() -> {

                    System.out.println(
                        "Task " + taskId +
                        " started: " +
                        Thread.currentThread()
                    );

                    try {
                        Thread.sleep(1000);
                    }
                    catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }

                    System.out.println("Task " + taskId + " completed");

                    return null;
                });
            }
        }
    }

    public static void main(String[] args) {

        System.out.println("===== JAVA 21 FEATURES =====");

        // 1. var
        System.out.println("\n1. VAR");

        var college = "Bannari Amman Institute of Technology";

        var year = 2026;

        System.out.println(college);
        System.out.println(year);

        // 2. Records
        System.out.println("\n2. EMPLOYEE RECORD");

        Employee e1 = new Employee(101, "Priya", 35000);

        Employee e2 = new Employee(102, "Arun", 40000);

        System.out.println(e1);
        System.out.println("Annual Salary: " + e1.getAnnualSalary());

        System.out.println("Employees equal: " + e1.equals(e2));

        // 3. Student record
        System.out.println("\n3. STUDENT RECORD");

        Student s1 = new Student(1, "Priya", 21, 9.2);

        Student s2 = new Student(2, "Arun", 22, 8.5);

        System.out.println(s1);
        System.out.println(s1.getGrade());

        // 4. Text blocks
        System.out.println("\n4. TEXT BLOCK");

        displaySQLQuery();

        // 5. instanceof pattern matching
        System.out.println("\n5. INSTANCEOF PATTERN MATCHING");

        Object obj = "Java Programming";

        checkObject(obj);

        // 6. Switch expressions
        System.out.println("\n6. SWITCH EXPRESSION");

        System.out.println(getDepartment(1));

        // 7. Sealed payment hierarchy
        System.out.println("\n7. SEALED PAYMENT + SWITCH PATTERN");

        Payment p1 = new Card(25000);

        Payment p2 = new Upi(5000);

        Payment p3 = new Cash(1000);

        System.out.println("Card Fee: " + calculatePaymentFee(p1));

        System.out.println("UPI Fee: " + calculatePaymentFee(p2));

        System.out.println("Cash Fee: " + calculatePaymentFee(p3));

        // 8. Record patterns
        System.out.println("\n8. RECORD PATTERNS");

        System.out.println(classifyStudent(s1));

        System.out.println(classifyStudent(s2));

        // 9. Immutable collections in records
        System.out.println("\n9. IMMUTABLE TEAM");

        Team team = new Team(
            new ArrayList<>(List.of("Priya", "Arun", "Kumar"))
        );

        System.out.println(team.members());

        // 10. Virtual threads
        System.out.println("\n10. VIRTUAL THREADS");

        executeVirtualThreads();

        System.out.println("\nPROGRAM COMPLETED");
    }
}