package Day22.java_streams;
import java.util.*;
import java.util.stream.*;

public class StreamPractice {

    public static void main(String[] args) {
    

        List<Employee> employees = Arrays.asList(
            new Employee(1, "Arun", "IT", 40000),
            new Employee(2, "Bala", "IT", 50000),
            new Employee(3, "Divya", "HR", 35000),
            new Employee(4, "Kavi", "HR", 45000),
            new Employee(5, "Ezhil", "Finance", 30000),
            new Employee(6, "Farah", "Finance", 60000)
        );

        System.out.println("Employee Test Dataset");

        employees.forEach(System.out::println);
        // Requirement 1:
        // Find employees whose salary is greater than 40000.
        // Return only their names.
        List<String> highEarnerNames = employees.stream()
                .filter(e -> e.getSalary() > 40000)
                .map(Employee::getName)
                .toList();

        System.out.println("\nEmployees with salary > 40000:");
        System.out.println(highEarnerNames);

        // Requirement 2:
        // Group employees by department and calculate average salary.
        Map<String, Double> avgSalaryByDept = employees.stream()
                .collect(Collectors.groupingBy(
                        Employee::getDepartment,
                        Collectors.averagingDouble(Employee::getSalary)
                ));

        System.out.println("\nAverage salary by department:");
        System.out.println(avgSalaryByDept);

        // Requirement 3:
        // Group employees by department and find the highest-paid employee in each.
        Map<String, Optional<Employee>> highestPaidByDept = employees.stream()
                .collect(Collectors.groupingBy(
                        Employee::getDepartment,
                        Collectors.maxBy(Comparator.comparingDouble(Employee::getSalary))
                ));

        System.out.println("\nHighest-paid employee by department:");
        highestPaidByDept.forEach((dept, emp) ->
                System.out.println(dept + " -> " + emp.map(Employee::toString).orElse("None"))
        );
    }
}