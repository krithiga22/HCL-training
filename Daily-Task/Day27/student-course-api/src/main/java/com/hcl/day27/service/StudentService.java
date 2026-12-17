package com.hcl.day27.service;

import com.hcl.day27.dto.PageResponse;
import com.hcl.day27.dto.StudentRequest;
import com.hcl.day27.dto.StudentResponse;
import com.hcl.day27.entity.Course;
import com.hcl.day27.entity.Department;
import com.hcl.day27.entity.Student;
import com.hcl.day27.exception.BadRequestException;
import com.hcl.day27.exception.DuplicateResourceException;
import com.hcl.day27.exception.ResourceNotFoundException;
import com.hcl.day27.repository.CourseRepository;
import com.hcl.day27.repository.DepartmentRepository;
import com.hcl.day27.repository.StudentRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class StudentService {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("id", "name", "email");

    private final StudentRepository studentRepository;
    private final DepartmentRepository departmentRepository;
    private final CourseRepository courseRepository;

    public StudentService(
            StudentRepository studentRepository,
            DepartmentRepository departmentRepository,
            CourseRepository courseRepository) {
        this.studentRepository = studentRepository;
        this.departmentRepository = departmentRepository;
        this.courseRepository = courseRepository;
    }

    @Transactional
    public StudentResponse createStudent(StudentRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase(Locale.ROOT);
        if (studentRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new DuplicateResourceException("Email already registered: " + normalizedEmail);
        }

        Department department = departmentRepository.findById(request.departmentId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Department not found with id: " + request.departmentId()
                ));

        Student student = new Student(request.name().trim(), normalizedEmail, department);
        if (request.courseIds() != null && !request.courseIds().isEmpty()) {
            List<Course> courses = courseRepository.findAllById(request.courseIds());
            if (courses.size() != request.courseIds().size()) {
                throw new ResourceNotFoundException("One or more requested course IDs do not exist");
            }
            courses.forEach(student::enrollCourse);
        }

        Student saved = studentRepository.save(student);
        return StudentResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public StudentResponse getStudentById(Long id) {
        Student student = studentRepository.findWithDetailsById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + id));
        return StudentResponse.from(student);
    }

    // Two-step fetch avoids N+1 queries while preserving SQL LIMIT/OFFSET pagination
    @Transactional(readOnly = true)
    public PageResponse<StudentResponse> getStudentsPaginated(int page, int size, String sortBy, String sortDir) {
        if (!ALLOWED_SORT_FIELDS.contains(sortBy)) {
            throw new BadRequestException("Invalid sortBy field '" + sortBy + "'. Allowed: " + ALLOWED_SORT_FIELDS);
        }
        Sort.Direction direction = "DESC".equalsIgnoreCase(sortDir) ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));

        Page<Long> idPage = studentRepository.findStudentIdsPage(pageable);
        if (idPage.isEmpty()) {
            return PageResponse.from(Page.empty(pageable));
        }

        Map<Long, Student> loadedById = studentRepository.findAllWithDetailsByIdIn(idPage.getContent()).stream()
                .collect(Collectors.toMap(Student::getId, Function.identity()));

        List<StudentResponse> orderedResponses = idPage.getContent().stream()
                .map(id -> StudentResponse.from(loadedById.get(id)))
                .toList();

        Page<StudentResponse> resultPage = new PageImpl<>(orderedResponses, pageable, idPage.getTotalElements());
        return PageResponse.from(resultPage);
    }

    // Unfixed N+1 demonstration: findAll() loads students only, then StudentResponse.from()
    // triggers extra SELECT queries per student for department and courses.
    @Transactional(readOnly = true)
    public List<StudentResponse> getAllStudentsWithNPlusOneProblem() {
        return studentRepository.findAll().stream()
                .map(StudentResponse::from)
                .toList();
    }

    // Fixed unpaginated list using JOIN FETCH
    @Transactional(readOnly = true)
    public List<StudentResponse> getAllStudentsOptimized() {
        return studentRepository.findAllWithDepartmentAndCourses().stream()
                .map(StudentResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<StudentResponse> getStudentsByCourse(Long courseId, String courseName) {
        String normalizedName = (courseName == null || courseName.isBlank()) ? null : courseName.trim();
        if (courseId == null && normalizedName == null) {
            throw new BadRequestException("Provide either courseId or courseName query parameter");
        }
        return studentRepository.findByCourseIdOrCourseName(courseId, normalizedName).stream()
                .map(StudentResponse::from)
                .toList();
    }
}
