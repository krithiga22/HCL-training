package com.example.studentmanagement.service;

import com.example.studentmanagement.dto.StudentPatchRequest;
import com.example.studentmanagement.dto.StudentRequest;
import com.example.studentmanagement.dto.StudentResponse;
import com.example.studentmanagement.entity.Student;
import com.example.studentmanagement.exception.InvalidRequestException;
import com.example.studentmanagement.exception.StudentNotFoundException;
import com.example.studentmanagement.logging.LogSanitizer;
import com.example.studentmanagement.repository.StudentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class StudentService {

    private static final Logger LOGGER = LoggerFactory.getLogger(StudentService.class);

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @Transactional(readOnly = true)
    public List<StudentResponse> getAllStudents() {
        List<StudentResponse> students = studentRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
        LOGGER.info("Retrieved student list count={}", students.size());
        return students;
    }

    @Transactional(readOnly = true)
    public StudentResponse getStudentById(Long id) {
        LOGGER.debug("Looking up student id={}", id);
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
        LOGGER.info("Created student id={} department={} email={}",
                saved.getId(),
                saved.getDepartment(),
                LogSanitizer.maskEmail(saved.getEmail()));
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
        LOGGER.info("Updated student id={} department={} email={}",
                updated.getId(),
                updated.getDepartment(),
                LogSanitizer.maskEmail(updated.getEmail()));
        return toResponse(updated);
    }

    @Transactional
    public StudentResponse patchStudent(Long id, StudentPatchRequest request) {
        if (request.getName() == null
                && request.getEmail() == null
                && request.getDepartment() == null
                && request.getAge() == null) {
            LOGGER.warn("Empty partial update rejected for student id={}", id);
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
        LOGGER.info("Patched student id={} department={} email={}",
                updated.getId(),
                updated.getDepartment(),
                LogSanitizer.maskEmail(updated.getEmail()));
        return toResponse(updated);
    }

    @Transactional
    public void deleteStudent(Long id) {
        Student student = findStudentOrThrow(id);
        studentRepository.delete(student);
        LOGGER.info("Deleted student id={}", id);
    }

    private Student findStudentOrThrow(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> {
                    LOGGER.warn("Student lookup failed: student not found id={}", id);
                    return new StudentNotFoundException(id);
                });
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
