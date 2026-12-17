package com.hcl.day27.repository;

import com.hcl.day27.entity.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {

    boolean existsByEmailIgnoreCase(String email);

    // Fixed N+1 lookup for unpaginated list using JOIN FETCH
    @Query("SELECT DISTINCT s FROM Student s JOIN FETCH s.department LEFT JOIN FETCH s.courses")
    List<Student> findAllWithDepartmentAndCourses();

    // Fixed paginated query: Step 1 fetches IDs cleanly via SQL LIMIT/OFFSET
    @Query("SELECT s.id FROM Student s")
    Page<Long> findStudentIdsPage(Pageable pageable);

    // Fixed paginated query: Step 2 loads Student + Department + Courses in 1 query for the current page
    @EntityGraph(attributePaths = {"department", "courses"})
    @Query("SELECT DISTINCT s FROM Student s WHERE s.id IN :ids")
    List<Student> findAllWithDetailsByIdIn(@Param("ids") Collection<Long> ids);

    @EntityGraph(attributePaths = {"department", "courses"})
    Optional<Student> findWithDetailsById(Long id);

    // Task 4: Find students enrolled in a given course (by courseId or courseName)
    @Query("""
            SELECT DISTINCT s FROM Student s
            JOIN FETCH s.department
            LEFT JOIN FETCH s.courses
            WHERE EXISTS (
                SELECT 1 FROM s.courses c
                WHERE (:courseId IS NULL OR c.id = :courseId)
                  AND (:courseName IS NULL OR LOWER(c.title) = LOWER(:courseName))
            )
            """)
    List<Student> findByCourseIdOrCourseName(
            @Param("courseId") Long courseId,
            @Param("courseName") String courseName
    );
}

