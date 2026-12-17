package com.hcl.studentapi;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class StudentApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void crudValidationCustomDepartmentAndProblemDetailWorkEndToEnd() throws Exception {
        // 1. Bean Validation + Custom @ValidDepartment failure -> 400 ProblemDetail
        mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "A",
                                  "email": "bad-email",
                                  "department": "BIO",
                                  "age": -3
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.title").value("Validation Failed"))
                .andExpect(jsonPath("$.errors.name").exists())
                .andExpect(jsonPath("$.errors.email").exists())
                .andExpect(jsonPath("$.errors.department").exists())
                .andExpect(jsonPath("$.errors.age").exists());

        // 2. Create Student (lowercase department accepted and normalized) -> 201 Created
        MvcResult createResult = mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Ananya Sharma",
                                  "email": "Ananya.Sharma@Example.com",
                                  "department": "cse",
                                  "age": 21
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("ananya.sharma@example.com"))
                .andExpect(jsonPath("$.department").value("CSE"))
                .andReturn();

        Long id = objectMapper.readTree(createResult.getResponse().getContentAsString()).get("id").asLong();

        // 3. Duplicate email -> 409 Conflict ProblemDetail
        mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Duplicate Student",
                                  "email": "ananya.sharma@example.com",
                                  "department": "IT",
                                  "age": 22
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.title").value("Duplicate Email"));

        // 4. Get All -> 200 OK
        mockMvc.perform(get("/api/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        // 5. Get By ID -> 200 OK, and Invalid/Missing ID -> 400 / 404 ProblemDetail
        mockMvc.perform(get("/api/students/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Ananya Sharma"));

        mockMvc.perform(get("/api/students/-1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        mockMvc.perform(get("/api/students/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.title").value("Student Not Found"));

        // 6. Update Student -> 200 OK
        mockMvc.perform(put("/api/students/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Ananya R Sharma",
                                  "email": "ananya.r@example.com",
                                  "department": "IT",
                                  "age": 22
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.department").value("IT"))
                .andExpect(jsonPath("$.age").value(22));

        // 7. Delete Student -> 204 No Content, then Get -> 404 Not Found
        mockMvc.perform(delete("/api/students/" + id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/students/" + id))
                .andExpect(status().isNotFound());
    }

    @Test
    void exportOpenApiSpecAndVerifyPaths() throws Exception {
        MvcResult docsResult = mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.servers[0].url").value("http://localhost:8080"))
                .andExpect(jsonPath("$.components.schemas.StudentRequest.required.length()").value(4))
                .andExpect(jsonPath("$.components.schemas.StudentRequest.properties.email.format").value("email"))
                .andExpect(jsonPath("$.paths['/api/students/{id}'].get.parameters[0].schema.minimum").value(1))
                .andExpect(jsonPath("$.paths['/api/students']").exists())
                .andExpect(jsonPath("$.paths['/api/students/{id}']").exists())
                .andReturn();

        Object parsed = objectMapper.readValue(docsResult.getResponse().getContentAsString(), Object.class);
        String prettyJson = objectMapper.writer(SerializationFeature.INDENT_OUTPUT).writeValueAsString(parsed);

        Path outputPath = Path.of("openapi", "student-api-openapi.json");
        Files.createDirectories(outputPath.getParent());
        Files.writeString(outputPath, prettyJson);
    }
}
