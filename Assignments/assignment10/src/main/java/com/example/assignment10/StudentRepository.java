package com.example.assignment10;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Stores student records in memory (no database required).
 * Single responsibility: data storage and retrieval only.
 */
public class StudentRepository {

    private final List<String> students = new ArrayList<>();

    public void save(String name, String email) {
        students.add(name.trim() + " <" + email.trim() + ">");
    }

    public List<String> findAll() {
        return Collections.unmodifiableList(students);
    }
}

