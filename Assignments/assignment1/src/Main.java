import java.util.*;
import java.util.function.*;

public class Main {
    public static void main(String[] args) {

        // Step 1: Store 10 students in ArrayList
        List<Student> students = new ArrayList<>();

        students.add(new Student(101, "Arun", 40));
        students.add(new Student(102, "Baskar", 85));
        students.add(new Student(103, "Mena", 40));
        students.add(new Student(104, "Divya", 38));
        students.add(new Student(105, "priya", 30));
        students.add(new Student(106, "Jothi", 70));
        students.add(new Student(107, "Hari", 65));
        students.add(new Student(108, "Indhu", 30));
        students.add(new Student(109, "Krithi", 78));
        students.add(new Student(110, "lala", 55));

        // Step 2: Predicate - Filter students with marks >= 50
        Predicate<Student> passed = s -> s.getMarks() >= 50;

        // Step 3: Function - Convert Student into display String
        Function<Student, String> display =
                s -> "ID: " + s.getStudentId()
                   + ", Name: " + s.getName()
                   + ", Marks: " + s.getMarks();

        // Step 4: Consumer - Print the result
        Consumer<String> print = s -> System.out.println(s);

        // Step 5: Process students using Stream API
        System.out.println("Students who scored 50 or above:");
        students.stream()
                .filter(passed)
                .map(display)
                .forEach(print);
    }
}