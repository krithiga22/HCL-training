//package com.assignment;

public class DebugExample {

    public static void main(String[] args) {

        int totalMarks = 100;
        int numberOfStudents = 0;

        if (numberOfStudents > 0) {
            int average = totalMarks / numberOfStudents;
            System.out.println("Average: " + average);
        } else {
            System.out.println("Cannot calculate average: No students found.");
        }
    }
}