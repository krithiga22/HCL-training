package com.example.studentmanagement;

import com.example.studentmanagement.logging.CorrelationIdFilter;
import com.example.studentmanagement.logging.LogSanitizer;
import com.example.studentmanagement.service.StudentService;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class LoggingAndMonitoringTest {

    private static final Logger LOGGER = LoggerFactory.getLogger(LoggingAndMonitoringTest.class);

    @Autowired
    private MockMvc mockMvc;

    @MockitoSpyBean
    private StudentService studentService;

    @Test
    void sanitizerMasksEmailsAndRedactsCredentials() {
        assertEquals("a*****@example.com", LogSanitizer.maskEmail("ananya.sharma@example.com"));
        assertEquals("***", LogSanitizer.maskEmail(null));
        assertEquals("***", LogSanitizer.maskEmail("invalid-email"));

        String raw = "login attempt password=SuperSecret123 token=eyJhbGciOiJIUzI1NiJ9";
        String sanitized = LogSanitizer.redactSecrets(raw);
        assertFalse(sanitized.contains("SuperSecret123"));
        assertFalse(sanitized.contains("eyJhbGciOiJIUzI1NiJ9"));
        assertTrue(sanitized.contains("password=[REDACTED]"));
        assertTrue(sanitized.contains("token=[REDACTED]"));
    }

    @Test
    void logsStartupSuccessValidationWarningAndServiceFailureWithCorrelationId() throws Exception {
        // 1. Create student with correlation ID -> INFO log with masked email (no raw email logged)
        mockMvc.perform(post("/api/students")
                        .header(CorrelationIdFilter.CORRELATION_ID_HEADER, "a9-create-001")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Ananya Sharma",
                                  "email": "ananya.sharma@example.com",
                                  "department": "CSE",
                                  "age": 21
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string(CorrelationIdFilter.CORRELATION_ID_HEADER, "a9-create-001"));

        // 2. Request without correlation ID -> auto-generated UUID returned in response header
        mockMvc.perform(get("/api/students"))
                .andExpect(status().isOk())
                .andExpect(header().exists(CorrelationIdFilter.CORRELATION_ID_HEADER));

        // 3. Validation failure -> 400 + WARN log (field names only, no raw invalid email)
        mockMvc.perform(post("/api/students")
                        .header(CorrelationIdFilter.CORRELATION_ID_HEADER, "a9-validation-002")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "",
                                  "email": "bad-secret-email",
                                  "department": "CSE",
                                  "age": 0
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.correlationId").value("a9-validation-002"));

        // 4. Unexpected service failure -> 500 + ERROR log (redacts secrets in message)
        doThrow(new RuntimeException("Downstream error token=fake-jwt-abc"))
                .when(studentService).getStudentById(999L);

        mockMvc.perform(get("/api/students/999")
                        .header(CorrelationIdFilter.CORRELATION_ID_HEADER, "a9-error-003"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.correlationId").value("a9-error-003"));

        // 5. Actuator health & metrics endpoints available
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));

        mockMvc.perform(get("/actuator/metrics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.names").isArray());

        // MDC must be cleared after filter processing
        assertNull(MDC.get(CorrelationIdFilter.CORRELATION_ID_MDC_KEY));

        LOGGER.info("Assignment 9 verification run finished safely");

        Path logFile = Path.of("logs/student-management.log");
        assertTrue(Files.exists(logFile), "Expected log file at logs/student-management.log");
        String content = Files.readString(logFile);
        assertTrue(content.contains("corr=a9-create-001"));
        assertTrue(content.contains("email=a*****@example.com"));
        assertFalse(content.contains("ananya.sharma@example.com"));
        assertTrue(content.contains("corr=a9-validation-002"));
        assertTrue(content.contains("WARN"));
        assertFalse(content.contains("bad-secret-email"));
        assertTrue(content.contains("corr=a9-error-003"));
        assertTrue(content.contains("ERROR"));
        assertFalse(content.contains("fake-jwt-abc"));
    }
}
