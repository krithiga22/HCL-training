package com.example.books.controller;

import com.example.books.config.SecurityConfig;
import com.example.books.model.Book;
import com.example.books.service.BookService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BookController.class)
@Import(SecurityConfig.class)
class BookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BookService bookService;

    @Test
    void shouldReturn200() throws Exception {
        mockMvc.perform(get("/api/books").with(httpBasic("user", "user123"))).andExpect(status().isOk());
    }

    @Test
    void shouldReturn200WhenBookExists() throws Exception {
        when(bookService.getBookById(1L)).thenReturn(new Book(1L, "Java Basics", "James", 500.0));

        mockMvc.perform(get("/api/books/1").with(httpBasic("user", "user123"))).andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1)).andExpect(jsonPath("$.title").value("Java Basics"));
    }

    @Test
    void shouldReturn201() throws Exception {
        mockMvc.perform(
                post("/api/books").with(httpBasic("user", "user123")).contentType("application/json").content("""
                        {
                            "title": "Java Basics",
                            "author": "James",
                            "price": 500
                        }
                        """)).andExpect(status().isCreated());
    }

    @Test
    void shouldReturn400() throws Exception {
        mockMvc.perform(
                post("/api/books").with(httpBasic("user", "user123")).contentType("application/json").content("""
                        {
                            "title": "",
                            "author": "James",
                            "price": 500
                        }
                        """)).andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturn400WhenPriceIsNotPositive() throws Exception {
        mockMvc.perform(
                post("/api/books").with(httpBasic("user", "user123")).contentType("application/json").content("""
                        {
                            "title": "Java Basics",
                            "author": "James",
                            "price": -10
                        }
                        """)).andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturn401WhenUnauthenticated() throws Exception {
        mockMvc.perform(get("/api/books")).andExpect(status().isUnauthorized());
    }

    @Test
    void shouldReturn403() throws Exception {
        mockMvc.perform(get("/api/books/admin").with(httpBasic("user", "user123"))).andExpect(status().isForbidden());
    }

    @Test
    void shouldReturn200ForAdminEndpointWhenRoleIsAdmin() throws Exception {
        mockMvc.perform(get("/api/books/admin").with(httpBasic("admin", "admin123"))).andExpect(status().isOk())
                .andExpect(content().string("Admin access successful"));
    }

    @Test
    void shouldReturn404() throws Exception {
        mockMvc.perform(get("/api/books/999").with(httpBasic("user", "user123"))).andExpect(status().isNotFound());
    }
}
