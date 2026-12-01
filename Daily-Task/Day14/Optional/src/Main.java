package Day14.Optional.src;
import java.util.*;
public class Main {

    public static void main(String[] args) {
        StudentService service = new StudentService();
        // 1. Optional.of() and empty()
        System.out.println("1. FIND STUDENT");
        service.findStudent(101)
                .ifPresent(System.out::println);
        // 2. isPresent()
        System.out.println("\n2. CHECK STUDENT");
        if (service.findStudent(102).isPresent()) {
            System.out.println("Student exists");
        }
        // 3. ifPresent()
        System.out.println("\n3. PRINT NAME");
        service.findStudent(101)
                .ifPresent(s ->
                    System.out.println(s.getName())
                );
        // 4. map()
        System.out.println("\n4. MAP");
        String name = service.getStudentName(102)
                .orElse("Name not available");
        System.out.println("Student Name: " + name);
        // 5. ofNullable()
        System.out.println("\n5. OF NULLABLE");
        service.findStudentByEmail("arun@gmail.com")
                .ifPresent(System.out::println);
        // 6. orElse()
        System.out.println("\n6. ORELSE");
        Student defaultStudent =
                service.getStudentOrDefault(105);
        System.out.println(defaultStudent);
        // 7. orElseGet()
        System.out.println("\n7. ORELSEGET");
        Student guest =
                service.getStudentOrCreate(105);
        System.out.println(guest);
        // 8. flatMap()
        System.out.println("\n8. FLATMAP");
        service.getStudentEmailUsingFlatMap(101)
                .ifPresent(System.out::println);
        // 9. orElseThrow()
        System.out.println("\n9. CUSTOM EXCEPTION");
        try {
            Student s = service.getStudentOrThrow(105);
            System.out.println(s);
        }
        catch (StudentNotFoundException e) {
            System.out.println(e.getMessage());
        }
    }
}

