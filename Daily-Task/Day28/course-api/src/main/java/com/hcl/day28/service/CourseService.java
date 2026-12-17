package com.hcl.day28.service;

import com.hcl.day28.dto.CourseRequest;
import com.hcl.day28.dto.CourseResponse;
import com.hcl.day28.dto.PageResponse;
import com.hcl.day28.entity.Course;
import com.hcl.day28.exception.BadRequestException;
import com.hcl.day28.exception.DuplicateResourceException;
import com.hcl.day28.exception.ResourceNotFoundException;
import com.hcl.day28.repository.CourseRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.Set;

@Service
public class CourseService {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("id", "code", "title", "credits");

    private final CourseRepository courseRepository;

    public CourseService(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<CourseResponse> getAllCourses(int page, int size, String sortBy, String sortDir) {
        if (!ALLOWED_SORT_FIELDS.contains(sortBy)) {
            throw new BadRequestException("Invalid sortBy field '" + sortBy + "'. Allowed: " + ALLOWED_SORT_FIELDS);
        }
        Sort.Direction direction = "DESC".equalsIgnoreCase(sortDir) ? Sort.Direction.DESC : Sort.Direction.ASC;
        Page<CourseResponse> coursePage = courseRepository
                .findAll(PageRequest.of(page, size, Sort.by(direction, sortBy)))
                .map(CourseResponse::from);
        return PageResponse.from(coursePage);
    }

    @Transactional(readOnly = true)
    public CourseResponse getCourseById(Long id) {
        return CourseResponse.from(findCourseOrThrow(id));
    }

    @Transactional
    public CourseResponse createCourse(CourseRequest request) {
        String code = request.code().trim().toUpperCase(Locale.ROOT);
        if (courseRepository.existsByCodeIgnoreCase(code)) {
            throw new DuplicateResourceException("Course code already exists: " + code);
        }

        Course course = new Course(code, request.title().trim(), request.credits());
        return CourseResponse.from(courseRepository.save(course));
    }

    @Transactional
    public CourseResponse updateCourse(Long id, CourseRequest request) {
        Course course = findCourseOrThrow(id);
        String code = request.code().trim().toUpperCase(Locale.ROOT);

        if (courseRepository.existsByCodeIgnoreCaseAndIdNot(code, id)) {
            throw new DuplicateResourceException("Course code already exists: " + code);
        }

        course.setCode(code);
        course.setTitle(request.title().trim());
        course.setCredits(request.credits());
        return CourseResponse.from(courseRepository.save(course));
    }

    @Transactional
    public void deleteCourse(Long id) {
        Course course = findCourseOrThrow(id);
        courseRepository.delete(course);
    }

    private Course findCourseOrThrow(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + id));
    }
}
