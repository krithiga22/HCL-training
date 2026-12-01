package Day14.Optional.src;
import java.util.*;

public class StudentService {

    private List<Student> students = Arrays.asList(
        new Student(101, "Arun", "arun@gmail.com"),
        new Student(102, "Priya", "priya@gmail.com"),
        new Student(103, "Kavin", "kavin@gmail.com")
    );

    // 1. Find student using Optional
    public Optional<Student> findStudent(int id) {

        for (Student s : students) {

            if (s.getId() == id) {
                return Optional.of(s);
            }
        }

        return Optional.empty();
    }

    // 2. Search using Optional.ofNullable()
    public Optional<Student> findStudentByEmail(String email) {

        Student found = null;

        for (Student s : students) {
            if (s.getEmail().equalsIgnoreCase(email)) {
                found = s;
                break;
            }
        }

        return Optional.ofNullable(found);
    }

    // 3. Get student name using map()
    public Optional<String> getStudentName(int id) {

        return findStudent(id)
                .map(Student::getName);
    }

    // 4. Get student email using map()
    public Optional<String> getStudentEmail(int id) {

        return findStudent(id)
                .map(Student::getEmail);
    }

    // 5. Get student or default using orElse()
    public Student getStudentOrDefault(int id) {

        return findStudent(id)
                .orElse(new Student(
                    0, "Unknown", "unknown@gmail.com"
                ));
    }

    // 6. Get student using orElseGet()
    public Student getStudentOrCreate(int id) {

        return findStudent(id)
                .orElseGet(() -> new Student(
                    0, "Guest", "guest@gmail.com"
                ));
    }

    // 7. Get student or throw custom exception
    public Student getStudentOrThrow(int id) {

        return findStudent(id)
                .orElseThrow(() ->
                    new StudentNotFoundException(
                        "Student with ID " + id + " not found"
                    )
                );
    }

    // 8. Example of flatMap()
    public Optional<String> getStudentEmailUsingFlatMap(int id) {

        return findStudent(id)
                .flatMap(student ->
                    findStudentByEmail(student.getEmail())
                        .map(Student::getEmail)
                );
    }
}
