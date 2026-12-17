package com.hcl.day28;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hcl.day28.repository.CourseRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class CourseApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CourseRepository courseRepository;

    @BeforeEach
    void setUp() {
        courseRepository.deleteAll();
    }

    @Test
    void fullCourseCrudValidationAndPaginationWork() throws Exception {
        // 1. Validation error -> 400 ProblemDetail
        mockMvc.perform(post("/api/courses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "code": "",
                                  "title": "X",
                                  "credits": 0
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.code").exists())
                .andExpect(jsonPath("$.errors.title").exists())
                .andExpect(jsonPath("$.errors.credits").exists());

        // 2. Create two courses -> 201 Created
        MvcResult first = mockMvc.perform(post("/api/courses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "code": "CS401",
                                  "title": "Distributed Java",
                                  "credits": 4
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value("CS401"))
                .andReturn();

        Long firstId = objectMapper.readTree(first.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(post("/api/courses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "code": "CS402",
                                  "title": "Spring Data JPA",
                                  "credits": 3
                                }
                                """))
                .andExpect(status().isCreated());

        // 3. Duplicate course code -> 409 Conflict
        mockMvc.perform(post("/api/courses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "code": "cs401",
                                  "title": "Duplicate Course",
                                  "credits": 3
                                }
                                """))
                .andExpect(status().isConflict());

        // 4. Paginated GET -> 200 OK
        mockMvc.perform(get("/api/courses")
                        .param("page", "0")
                        .param("size", "1")
                        .param("sortBy", "code")
                        .param("sortDir", "DESC"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].code").value("CS402"))
                .andExpect(jsonPath("$.totalElements").value(2));

        // 5. Invalid sortBy field -> 400 Bad Request
        mockMvc.perform(get("/api/courses").param("sortBy", "unknownField"))
                .andExpect(status().isBadRequest());

        // 6. Get by ID -> 200 OK
        mockMvc.perform(get("/api/courses/" + firstId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Distributed Java"));

        // 7. Update same course keeping its code -> 200 OK
        mockMvc.perform(put("/api/courses/" + firstId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "code": "CS401",
                                  "title": "Microservices Fundamentals",
                                  "credits": 5
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.credits").value(5));

        // 8. Delete -> 204 No Content, then GET -> 404 Not Found
        mockMvc.perform(delete("/api/courses/" + firstId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/courses/" + firstId))
                .andExpect(status().isNotFound());
    }
}
