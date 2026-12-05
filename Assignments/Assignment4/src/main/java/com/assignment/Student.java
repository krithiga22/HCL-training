
public class Student {

    private int id;
    private String name;
    private double mark1;
    private double mark2;
    private double mark3;

    public Student(int id, String name, double mark1,
                   double mark2, double mark3) {
        this.id = id;
        this.name = name;
        this.mark1 = mark1;
        this.mark2 = mark2;
        this.mark3 = mark3;
    }

    public double calculateAverage() {
      //  return (mark1 + mark2 + mark3) / 2; // Logical defect
      return (mark1 + mark2 + mark3) / 3;
    }

    public String getName() {
        return name;
    }
}
