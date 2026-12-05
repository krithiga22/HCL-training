
public class App {

    public static void main(String[] args) {

        int[] marks = {80, 70, 90};

        int total = 0;

        for (int mark : marks) {
            total = total + mark;
        }

        // Intentional logical defect
        int average = total / marks.length;

        System.out.println("Total Marks: " + total);
        System.out.println("Average Marks: " + average);
    }
}
