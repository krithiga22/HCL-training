package com.hcl.studentapi.service;

import com.hcl.studentapi.dto.StudentRequest;
import com.hcl.studentapi.dto.StudentResponse;
import com.hcl.studentapi.entity.Student;
import com.hcl.studentapi.exception.DuplicateEmailException;
import com.hcl.studentapi.exception.StudentNotFoundException;
import com.hcl.studentapi.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class StudentService {

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @Transactional(readOnly = true)
    public List<StudentResponse> getAllStudents() {
        return studentRepository.findAll().stream()
                .map(StudentResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public StudentResponse getStudentById(Long id) {
        Student student = findStudentOrThrow(id);
        return StudentResponse.from(student);
    }

    @Transactional
    public StudentResponse createStudent(StudentRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase(Locale.ROOT);
        if (studentRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new DuplicateEmailException(normalizedEmail);
        }

        Student student = new Student(
                request.name().trim(),
                normalizedEmail,
                request.department().trim().toUpperCase(Locale.ROOT),
                request.age()
        );
        return StudentResponse.from(studentRepository.save(student));
    }

    @Transactional
    public StudentResponse updateStudent(Long id, StudentRequest request) {
        Student student = findStudentOrThrow(id);
        String normalizedEmail = request.email().trim().toLowerCase(Locale.ROOT);

        if (studentRepository.existsByEmailIgnoreCaseAndIdNot(normalizedEmail, id)) {
            throw new DuplicateEmailException(normalizedEmail);
        }

        student.setName(request.name().trim());
        student.setEmail(normalizedEmail);
        student.setDepartment(request.department().trim().toUpperCase(Locale.ROOT));
        student.setAge(request.age());

        return StudentResponse.from(studentRepository.save(student));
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
}
