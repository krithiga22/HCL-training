
public class Student {

    private int id;
    private String name;
    private String department;
    private double marks;

    public Student(int id, String name,
                   String department, double marks) {
        this.id = id;
        this.name = name;
        this.department = department;
        this.marks = marks;
    }

    public void displayStudent() {
        System.out.println("Student ID: " + id);
        System.out.println("Name: " + name);
        System.out.println("Department: " + department);
        System.out.println("Marks: " + marks);
    }

    public static void main(String[] args) {
        Student student = new Student(
            101, "Krithiga", "IT", 90.5
        );

        student.displayStudent();
    }
}
