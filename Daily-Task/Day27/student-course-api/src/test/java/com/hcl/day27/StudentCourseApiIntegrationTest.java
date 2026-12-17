package com.hcl.day27;

import com.hcl.day27.entity.Course;
import com.hcl.day27.entity.Department;
import com.hcl.day27.entity.Student;
import com.hcl.day27.repository.CourseRepository;
import com.hcl.day27.repository.DepartmentRepository;
import com.hcl.day27.repository.StudentRepository;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;
import com.fasterxml.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
class StudentCourseApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private EntityManagerFactory entityManagerFactory;

    @Autowired
    private ObjectMapper objectMapper;

    private Department cse;
    private Course springCourse;

    @BeforeEach
    void setUp() {
        studentRepository.deleteAll();
        courseRepository.deleteAll();
        departmentRepository.deleteAll();

        Department cseDept = departmentRepository.save(new Department("CSE", "Computer Science"));
        cse = cseDept;
        Department it = departmentRepository.save(new Department("IT", "Information Technology"));

        springCourse = courseRepository.save(new Course("CS301", "Spring Boot", 4));
        Course sqlCourse = courseRepository.save(new Course("CS302", "MySQL Mastery", 3));

        Student s1 = new Student("Aarav", "aarav@hcl.edu", cse);
        s1.enrollCourse(springCourse);
        s1.enrollCourse(sqlCourse);

        Student s2 = new Student("Bhavya", "bhavya@hcl.edu", it);
        s2.enrollCourse(springCourse);

        Student s3 = new Student("Charan", "charan@hcl.edu", cse);
        s3.enrollCourse(sqlCourse);

        studentRepository.save(s1);
        studentRepository.save(s2);
        studentRepository.save(s3);
    }

    @Test
    void nPlusOneReproductionVsOptimizedJoinFetch() throws Exception {
        Statistics stats = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();

        // 1. Reproduce N+1 problem
        stats.clear();
        mockMvc.perform(get("/api/students/n-plus-one"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)));
        long nPlusOneQueries = stats.getPrepareStatementCount();

        // 2. Optimized JOIN FETCH executes 1 query total
        stats.clear();
        mockMvc.perform(get("/api/students/optimized"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[0].departmentCode").exists());
        long optimizedQueries = stats.getPrepareStatementCount();

        System.out.println("N+1 query count = " + nPlusOneQueries + ", Optimized JOIN FETCH query count = " + optimizedQueries);
        assertTrue(nPlusOneQueries > 3, "Expected > 3 queries in N+1 endpoint, got " + nPlusOneQueries);
        assertTrue(optimizedQueries <= 2, "Expected <= 2 queries with JOIN FETCH, got " + optimizedQueries);
    }

    @Test
    void paginationSortingAndCourseEnrollmentQueryWork() throws Exception {
        // Page 0, size 2, sortBy name DESC -> Charan, Bhavya
        mockMvc.perform(get("/api/students")
                        .param("page", "0")
                        .param("size", "2")
                        .param("sortBy", "name")
                        .param("sortDir", "DESC"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.content[0].name").value("Charan"))
                .andExpect(jsonPath("$.content[1].name").value("Bhavya"))
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.totalPages").value(2));

        // Page 1, size 2, sortBy name DESC -> Aarav
        mockMvc.perform(get("/api/students")
                        .param("page", "1")
                        .param("size", "2")
                        .param("sortBy", "name")
                        .param("sortDir", "DESC"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].name").value("Aarav"));

        // Find students by courseId
        mockMvc.perform(get("/api/students/by-course")
                        .param("courseId", springCourse.getId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        // Find students by courseName
        mockMvc.perform(get("/api/students/by-course")
                        .param("courseName", "MySQL Mastery"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void createAndRetrieveStudentWithDepartmentAndCourses() throws Exception {
        String body = """
                {
                  "name": "Divya",
                  "email": "divya@hcl.edu",
                  "departmentId": %d,
                  "courseIds": [%d]
                }
                """.formatted(cse.getId(), springCourse.getId());

        MvcResult created = mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Divya"))
                .andExpect(jsonPath("$.departmentCode").value("CSE"))
                .andExpect(jsonPath("$.courses", hasSize(1)))
                .andReturn();

        Long studentId = objectMapper.readTree(created.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(get("/api/students/" + studentId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("divya@hcl.edu"))
                .andExpect(jsonPath("$.courses[0].code").value("CS301"));
    }
}
