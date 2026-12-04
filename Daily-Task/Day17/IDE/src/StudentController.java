package Day17.IDE.src;


public class StudentController {

    StudentService service = new StudentService();

    public void createStudent() {

        System.out.println("Controller: Request received");

        service.saveStudent();
    }
}
