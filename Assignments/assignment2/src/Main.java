
import java.util.*;
import java.util.stream.*;

public class Main {

    // Optional: Search student by ID
    public static Optional<Student> findStudent(
            List<Student> students, int id) {

        return students.stream()
                .filter(s -> s.getStudentId() == id)
                .findFirst();
    }

    // Switch expression: Calculate grade
    public static String calculateGrade(double marks) {

        return switch ((int) marks / 10) {
            case 10, 9 -> "A";
            case 8 -> "B";
            case 7 -> "C";
            case 6 -> "D";
            case 5 -> "E";
            default -> "F";
        };
    }

    public static void main(String[] args) {

        // 1. Create student collection
        List<Student> students = new ArrayList<>();

        students.add(new Student(101, "Arun", 75));
        students.add(new Student(102, "Baskar", 95));
        students.add(new Student(103, "Charan", 68));
        students.add(new Student(104, "Divya", 80));
        students.add(new Student(105, "Ezhil", 65));
        students.add(new Student(106, "Jothi", 90));
        students.add(new Student(107, "Hari", 95));
        students.add(new Student(108, "Indhu", 79));
        students.add(new Student(109, "Krithi", 98));
        students.add(new Student(110, "Lala", 55));

        // 2. Count passed students
        long passedCount = students.stream()
                .filter(s -> s.getMarks() >= 50)
                .count();

        // 3. Find highest marks
        double highestMark = students.stream()
                .mapToDouble(Student::getMarks)
                .max()
                .orElse(0.0);

        // 4. Calculate average marks
        double averageMark = students.stream()
                .mapToDouble(Student::getMarks)
                .average()
                .orElse(0.0);

        // 5. Search student using Optional
        int searchId = 109;

        Optional<Student> result =
                findStudent(students, searchId);

        String searchMessage = result
                .map(s -> "Found: " + s.getName()
                        + " (Marks: " + s.getMarks() + ")")
                .orElse("Student with ID " + searchId
                        + " not found.");

        // 6. Search for a student who does not exist
        int missingId = 999;

        String missingMessage = findStudent(students, missingId)
                .map(s -> "Found: " + s.getName())
                .orElse("Student with ID " + missingId
                        + " not found.");

        // 7. Create report using Text Block
        String report = """
                ====================================
                      STUDENT PERFORMANCE REPORT
                ====================================

                Total Students       : %d
                Passed Students      : %d
                Highest Marks        : %.2f
                Average Marks        : %.2f

                Student Search:
                %s
                %s

                ====================================
                """.formatted(
                    students.size(),
                    passedCount,
                    highestMark,
                    averageMark,
                    searchMessage,
                    missingMessage
                );

        System.out.println(report);

        // 8. Display student grades
        System.out.println("STUDENT GRADE DETAILS");
        System.out.println("------------------------------------");

        students.stream()
                .forEach(s -> System.out.println(
                        "ID: " + s.getStudentId()
                        + ", Name: " + s.getName()
                        + ", Marks: " + s.getMarks()
                        + ", Grade: " + calculateGrade(s.getMarks())
                ));
    }
}
