package com.example.books.logging;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.Status;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.example.books.health.BookCatalogHealthIndicator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class Day36LoggingMonitoringTest {

    private static final Logger LOGGER = LoggerFactory.getLogger(Day36LoggingMonitoringTest.class);

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldMaskEmailAddressesSafely() {
        assertEquals("k*****@gmail.com", EmailMasker.mask("krithiga@gmail.com"));
        assertEquals("a*****@example.org", EmailMasker.mask("a@example.org"));
        assertEquals("***", EmailMasker.mask(null));
        assertEquals("***", EmailMasker.mask("   "));
        assertEquals("***", EmailMasker.mask("not-an-email"));
        assertEquals("user", EmailMasker.maskIfEmail("user"));
        assertEquals("k*****@gmail.com", EmailMasker.maskIfEmail("krithiga@gmail.com"));
    }

    @Test
    void shouldGenerateCorrelationIdStoreInMdcAndClearAfterRequest() throws Exception {
        CorrelationIdFilter filter = new CorrelationIdFilter();
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/books");
        MockHttpServletResponse response = new MockHttpServletResponse();
        AtomicReference<String> mdcInsideRequest = new AtomicReference<>();

        MockFilterChain chain = new MockFilterChain() {
            @Override
            public void doFilter(
                    jakarta.servlet.ServletRequest req,
                    jakarta.servlet.ServletResponse res) {
                mdcInsideRequest.set(MDC.get(CorrelationIdFilter.CORRELATION_ID_MDC_KEY));
            }
        };

        filter.doFilter(request, response, chain);

        String headerId = response.getHeader(CorrelationIdFilter.CORRELATION_ID_HEADER);
        assertNotNull(headerId);
        assertFalse(headerId.isBlank());
        assertEquals(headerId, mdcInsideRequest.get());
        assertNull(MDC.get(CorrelationIdFilter.CORRELATION_ID_MDC_KEY));
    }

    @Test
    void shouldReuseIncomingCorrelationIdHeader() throws Exception {
        CorrelationIdFilter filter = new CorrelationIdFilter();
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/books");
        request.addHeader(CorrelationIdFilter.CORRELATION_ID_HEADER, "req-test-12345");
        MockHttpServletResponse response = new MockHttpServletResponse();
        AtomicReference<String> mdcInsideRequest = new AtomicReference<>();

        MockFilterChain chain = new MockFilterChain() {
            @Override
            public void doFilter(
                    jakarta.servlet.ServletRequest req,
                    jakarta.servlet.ServletResponse res) {
                mdcInsideRequest.set(MDC.get(CorrelationIdFilter.CORRELATION_ID_MDC_KEY));
            }
        };

        filter.doFilter(request, response, chain);

        assertEquals("req-test-12345", response.getHeader(CorrelationIdFilter.CORRELATION_ID_HEADER));
        assertEquals("req-test-12345", mdcInsideRequest.get());
        assertNull(MDC.get(CorrelationIdFilter.CORRELATION_ID_MDC_KEY));
    }

    @Test
    void shouldReportUpAndDownInBookCatalogHealthIndicator() {
        Health upHealth = new BookCatalogHealthIndicator(true).health();
        assertEquals(Status.UP, upHealth.getStatus());
        assertEquals(true, upHealth.getDetails().get("catalogReady"));

        Health downHealth = new BookCatalogHealthIndicator(false).health();
        assertEquals(Status.DOWN, downHealth.getStatus());
        assertEquals(false, downHealth.getDetails().get("catalogReady"));
    }

    @Test
    void shouldExposeHealthMetricsAndWriteJsonLogsWithCorrelationId() throws Exception {
        MvcResult generated = mockMvc.perform(get("/api/books").with(httpBasic("user", "user123")))
                .andExpect(status().isOk())
                .andExpect(header().exists(CorrelationIdFilter.CORRELATION_ID_HEADER))
                .andReturn();
        String generatedId = generated.getResponse().getHeader(CorrelationIdFilter.CORRELATION_ID_HEADER);
        assertNotNull(generatedId);

        mockMvc.perform(get("/api/books")
                .with(httpBasic("user", "user123"))
                .header(CorrelationIdFilter.CORRELATION_ID_HEADER, "day36-trace-001"))
                .andExpect(status().isOk())
                .andExpect(header().string(CorrelationIdFilter.CORRELATION_ID_HEADER, "day36-trace-001"));

        mockMvc.perform(get("/actuator/health").with(httpBasic("user", "user123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.components.bookCatalog.status").value("UP"));

        mockMvc.perform(get("/actuator/metrics").with(httpBasic("user", "user123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.names").isArray());

        // Log a masked email sample so the JSON log file shows masking in action
        MDC.put(CorrelationIdFilter.CORRELATION_ID_MDC_KEY, "day36-mask-check");
        try {
            LOGGER.info("Sample notification target email={}", EmailMasker.mask("krithiga@gmail.com"));
        } finally {
            MDC.remove(CorrelationIdFilter.CORRELATION_ID_MDC_KEY);
        }

        Path logFile = Path.of("logs/books-api.log");
        assertTrue(Files.exists(logFile), "Expected rolling log file to exist at logs/books-api.log");
        String content = Files.readString(logFile);
        assertTrue(content.contains("\"correlationId\":\"day36-trace-001\""));
        assertTrue(content.contains("k*****@gmail.com"));
        assertFalse(content.contains("krithiga@gmail.com"));
    }
}
