package com.hcl;
import com.google.gson.Gson;

class Student {
    int id;
    String name;
    String department;
}

public class App {
    public static void main(String[] args) {

        String json = """
                {
                    "id": 101,
                    "name": "Krithiga",
                    "department": "IT"
                }
                """;

        Gson gson = new Gson();

        Student student = gson.fromJson(json, Student.class);

        System.out.println("Student ID: " + student.id);
        System.out.println("Student Name: " + student.name);
        System.out.println("Department: " + student.department);
    }
}