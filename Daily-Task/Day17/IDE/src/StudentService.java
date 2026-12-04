package Day17.IDE.src;


public class StudentService {

    StudentRepository repository = new StudentRepository();

    public void saveStudent() {

        System.out.println("Service: Saving student");

        repository.save();
    }
}
