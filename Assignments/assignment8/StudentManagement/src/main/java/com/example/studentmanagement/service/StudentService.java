package com.example.studentmanagement.service;

import com.example.studentmanagement.dto.StudentPatchRequest;
import com.example.studentmanagement.dto.StudentRequest;
import com.example.studentmanagement.dto.StudentResponse;
import com.example.studentmanagement.entity.Student;
import com.example.studentmanagement.exception.InvalidRequestException;
import com.example.studentmanagement.exception.StudentNotFoundException;
import com.example.studentmanagement.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class StudentService {

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @Transactional(readOnly = true)
    public List<StudentResponse> getAllStudents() {
        return studentRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public StudentResponse getStudentById(Long id) {
        Student student = findStudentOrThrow(id);
        return toResponse(student);
    }

    @Transactional
    public StudentResponse createStudent(StudentRequest request) {
        Student student = new Student(
                request.getName().trim(),
                request.getEmail().trim(),
                request.getDepartment().trim(),
                request.getAge()
        );
        Student saved = studentRepository.save(student);
        return toResponse(saved);
    }

    @Transactional
    public StudentResponse updateStudent(Long id, StudentRequest request) {
        Student student = findStudentOrThrow(id);
        student.setName(request.getName().trim());
        student.setEmail(request.getEmail().trim());
        student.setDepartment(request.getDepartment().trim());
        student.setAge(request.getAge());

        Student updated = studentRepository.save(student);
        return toResponse(updated);
    }

    @Transactional
    public StudentResponse patchStudent(Long id, StudentPatchRequest request) {
        if (request.getName() == null
                && request.getEmail() == null
                && request.getDepartment() == null
                && request.getAge() == null) {
            throw new InvalidRequestException("At least one field must be provided for partial update");
        }

        Student student = findStudentOrThrow(id);

        if (request.getName() != null) {
            student.setName(request.getName().trim());
        }
        if (request.getEmail() != null) {
            student.setEmail(request.getEmail().trim());
        }
        if (request.getDepartment() != null) {
            student.setDepartment(request.getDepartment().trim());
        }
        if (request.getAge() != null) {
            student.setAge(request.getAge());
        }

        Student updated = studentRepository.save(student);
        return toResponse(updated);
    }

    @Transactional
    public void deleteStudent(Long id) {
        Student student = findStudentOrThrow(id);
        studentRepository.delete(student);
    }

    private Student findStudentOrThrow(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new StudentNotFoundException(id));
    }

    private StudentResponse toResponse(Student student) {
        return new StudentResponse(
                student.getId(),
                student.getName(),
                student.getEmail(),
                student.getDepartment(),
                student.getAge()
        );
    }
}
