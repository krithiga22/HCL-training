package Day15.Java_features.src;
public record Student(int id, String name, int age, double cgpa) {

    public Student {

        if (id <= 0) {
            throw new IllegalArgumentException("Invalid ID");
        }

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Invalid name");
        }

        if (age <= 0) {
            throw new IllegalArgumentException("Invalid age");
        }

        if (cgpa < 0 || cgpa > 10) {
            throw new IllegalArgumentException("CGPA must be between 0 and 10");
        }
    }

    public String getGrade() {

        return switch ((int) cgpa) {

            case 10, 9 -> "Excellent";

            case 8 -> "Good";

            case 7 -> "Average";

            default -> "Needs Improvement";
        };
    }
}