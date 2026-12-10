
package com.assessment;

public class Student {

    private int studentId;
    private String studentName;
    private String department;
    private int semester;

    private double subject1;
    private double subject2;
    private double subject3;

    public Student(int studentId, String studentName,
                   String department, int semester,
                   double subject1, double subject2,
                   double subject3) {

        this.studentId = studentId;
        this.studentName = studentName;
        this.department = department;
        this.semester = semester;

        this.subject1 = subject1;
        this.subject2 = subject2;
        this.subject3 = subject3;
    }

    public int getStudentId() {
        return studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public String getDepartment() {
        return department;
    }

    public int getSemester() {
        return semester;
    }

    public double getTotalMarks() {
        return subject1 + subject2 + subject3;
    }

    public double getPercentage() {
        return getTotalMarks() / 3.0;
    }

    public void displayStudent() {

        System.out.println(
            studentId + " | " +
            studentName + " | " +
            department + " | " +
            semester + " | " +
            subject1 + " | " +
            subject2 + " | " +
            subject3 + " | " +
            getTotalMarks() + " | " +
            getPercentage() + "%"
        );
    }
}
