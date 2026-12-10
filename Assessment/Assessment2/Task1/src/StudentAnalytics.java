
package com.assessment;

import java.util.List;
import java.util.Map;
import java.util.Comparator;
import java.util.Optional;
import java.util.LinkedHashMap;
import java.util.DoubleSummaryStatistics;
import java.util.concurrent.CompletableFuture;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class StudentAnalytics {

    private static Optional<Student> findStudentById(
            List<Student> students, int id) {

        return students.stream()
                .filter(student -> student.getStudentId() == id)
                .findFirst();
    }

    private static void generateDepartmentReport(
            List<Student> students) {

        Map<String, DoubleSummaryStatistics> departmentStats =
                students.stream()
                        .collect(Collectors.groupingBy(
                                Student::getDepartment,
                                LinkedHashMap::new,
                                Collectors.summarizingDouble(
                                        Student::getPercentage
                                )
                        ));

        departmentStats.forEach((department, stats) -> {

            System.out.println("\nDepartment: " + department);

            System.out.println("Total Students: " +
                    stats.getCount());

            System.out.printf("Average Percentage: %.2f%%%n",
                    stats.getAverage());

            System.out.printf("Highest Percentage: %.2f%%%n",
                    stats.getMax());

            System.out.printf("Lowest Percentage: %.2f%%%n",
                    stats.getMin());
        });
    }

    public static void main(String[] args) {

        // MODULE 1: Add and display 10 students

        List<Student> students = List.of(
            new Student(101, "Arun", "IT", 7, 85, 90, 80),
            new Student(102, "Priya", "CSE", 7, 90, 95, 88),
            new Student(103, "Karthik", "ECE", 6, 65, 70, 72),
            new Student(104, "Divya", "IT", 7, 78, 82, 85),
            new Student(105, "Rahul", "CSE", 6, 55, 60, 65),
            new Student(106, "Sneha", "ECE", 7, 92, 89, 95),
            new Student(107, "Vikram", "IT", 6, 70, 75, 80),
            new Student(108, "Anu", "CSE", 7, 88, 91, 93),
            new Student(109, "Bala", "ECE", 6, 60, 65, 70),
            new Student(110, "Meena", "IT", 7, 95, 96, 98)
        );

        System.out.println("===== ALL STUDENTS =====");
        students.forEach(Student::displayStudent);


        // MODULE 2: Filter students above 75%

        System.out.println("\n===== STUDENTS ABOVE 75% =====");

        Predicate<Student> highPerformer =
                s -> s.getPercentage() > 75;

        students.stream()
                .filter(highPerformer)
                .forEach(Student::displayStudent);


        // MODULE 3: Calculate average percentage

        System.out.println("\n===== AVERAGE PERCENTAGE =====");

        double averagePercentage = students.stream()
                .mapToDouble(Student::getPercentage)
                .average()
                .orElse(0.0);

        System.out.printf("Average Percentage: %.2f%%%n",
                averagePercentage);


        // MODULE 4: Find highest total marks

        System.out.println("\n===== TOPPER =====");

        Comparator<Student> marksComparator =
                Comparator.comparingDouble(Student::getTotalMarks);

        Optional<Student> topper = students.stream()
                .max(marksComparator);

        topper.ifPresent(Student::displayStudent);


        // MODULE 5: Group students by department

        System.out.println("\n===== DEPARTMENT GROUPING =====");

        Map<String, List<Student>> departmentGroups =
                students.stream()
                        .collect(Collectors.groupingBy(
                                Student::getDepartment,
                                LinkedHashMap::new,
                                Collectors.toList()
                        ));

        departmentGroups.forEach((department, studentList) -> {

            System.out.println("\nDepartment: " + department);

            studentList.forEach(Student::displayStudent);
        });


        // MODULE 6: Sort students by total marks

        System.out.println("\n===== STUDENTS SORTED BY MARKS =====");

        students.stream()
                .sorted(marksComparator.reversed())
                .forEach(Student::displayStudent);


        // MODULE 7: Search student using Optional

        System.out.println("\n===== SEARCH STUDENT =====");

        int searchId = 105;

        Optional<Student> foundStudent =
                findStudentById(students, searchId);

        foundStudent.ifPresentOrElse(
                Student::displayStudent,
                () -> System.out.println(
                        "Student not found with ID: " + searchId)
        );

        System.out.println("\n===== SEARCH UNAVAILABLE STUDENT =====");

        int unavailableId = 999;

        Optional<Student> missingStudent =
                findStudentById(students, unavailableId);

        missingStudent.ifPresentOrElse(
                Student::displayStudent,
                () -> System.out.println(
                        "Student not found with ID: " + unavailableId)
        );


        // MODULE 8: Department-wise performance report

        System.out.println("\n===== DEPARTMENT PERFORMANCE REPORT =====");

        generateDepartmentReport(students);


        // MODULE 9: Generate report asynchronously

        System.out.println("\n===== ASYNCHRONOUS REPORT =====");

        CompletableFuture<Void> reportFuture =
                CompletableFuture.runAsync(() -> {

                    System.out.println(
                            "Report running on thread: " +
                            Thread.currentThread().getName()
                    );

                    generateDepartmentReport(students);
                });

        System.out.println("Main thread continues execution...");

        reportFuture.join();

        System.out.println("\nAsynchronous report completed!");


        // MODULE 10: Immutable collections

        System.out.println("\n===== IMMUTABLE COLLECTIONS =====");

        List<Student> highPerformers =
                students.stream()
                        .filter(highPerformer)
                        .collect(Collectors.toList());

        // Create an immutable copy
        List<Student> immutableHighPerformers =
                List.copyOf(highPerformers);

        System.out.println("High Performer Count: " +
                immutableHighPerformers.size());

        System.out.println("Immutable High Performer Records:");

        immutableHighPerformers.forEach(Student::displayStudent);

        System.out.println("\nStudent list is immutable: " +
                !students.getClass().getName().contains("ArrayList"));

        System.out.println("Immutable copy created successfully.");
    }
}
