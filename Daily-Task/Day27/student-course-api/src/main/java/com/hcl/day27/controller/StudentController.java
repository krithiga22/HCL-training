package com.hcl.day27.controller;

import com.hcl.day27.dto.PageResponse;
import com.hcl.day27.dto.StudentRequest;
import com.hcl.day27.dto.StudentResponse;
import com.hcl.day27.service.StudentService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Validated
@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @PostMapping
    public ResponseEntity<StudentResponse> createStudent(@Valid @RequestBody StudentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(studentService.createStudent(request));
    }

    @GetMapping
    public ResponseEntity<PageResponse<StudentResponse>> getStudentsPaginated(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "5") @Min(1) @Max(50) int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "ASC") String sortDir) {
        return ResponseEntity.ok(studentService.getStudentsPaginated(page, size, sortBy, sortDir));
    }

    @GetMapping("/{id}")
    public ResponseEntity<StudentResponse> getStudentById(@PathVariable @Positive Long id) {
        return ResponseEntity.ok(studentService.getStudentById(id));
    }

    @GetMapping("/n-plus-one")
    public ResponseEntity<List<StudentResponse>> demonstrateNPlusOne() {
        return ResponseEntity.ok(studentService.getAllStudentsWithNPlusOneProblem());
    }

    @GetMapping("/optimized")
    public ResponseEntity<List<StudentResponse>> getAllStudentsOptimized() {
        return ResponseEntity.ok(studentService.getAllStudentsOptimized());
    }

    @GetMapping("/by-course")
    public ResponseEntity<List<StudentResponse>> getStudentsByCourse(
            @RequestParam(required = false) @Positive Long courseId,
            @RequestParam(required = false) String courseName) {
        return ResponseEntity.ok(studentService.getStudentsByCourse(courseId, courseName));
    }
}

