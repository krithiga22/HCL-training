package com.example.books.controller;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import com.example.books.config.SecurityConfig;
import com.example.books.service.BookService;

import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BookController.class)
@Import(SecurityConfig.class)
class BookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BookService bookService;

    @Test
    void shouldReturn200() throws Exception {

        mockMvc.perform(get("/api/books")
                .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors
                        .httpBasic("user", "user123")))
                .andExpect(status().isOk());
    }

    @Test
    void shouldReturn201() throws Exception {

        mockMvc.perform(post("/api/books")
                .with(httpBasic("user", "user123"))
                .contentType("application/json")
                .content("""
                        {
                            "title": "Java Basics",
                            "author": "James",
                            "price": 500
                        }
                        """))
                .andExpect(status().isCreated());
    }

    @Test
    void shouldReturn400() throws Exception {

        mockMvc.perform(post("/api/books")
                .with(httpBasic("user", "user123"))
                .contentType("application/json")
                .content("""
                        {
                            "title": "",
                            "author": "James",
                            "price": 500
                        }
                        """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturn403() throws Exception {

        mockMvc.perform(get("/api/books/admin")
                .with(httpBasic("user", "user123")))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldReturn404() throws Exception {

        mockMvc.perform(get("/api/books/999")
                .with(httpBasic("user", "user123")))
                .andExpect(status().isNotFound());
    }

}