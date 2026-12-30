package com.example.books.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.books.model.Book;
import com.example.books.service.BookService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/books")
public class BookController {

    private static final Logger LOGGER = LoggerFactory.getLogger(BookController.class);

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    // GET all books
    @GetMapping
    public List<Book> getAllBooks() {
        List<Book> books = bookService.getAllBooks();
        LOGGER.info("Fetched all books count={}", books.size());
        return books;
    }

    // GET book by ID
    @GetMapping("/{id}")
    public Book getBookById(@PathVariable Long id) {

        Book book = bookService.getBookById(id);

        if (book == null) {
            LOGGER.warn("Book not found for id={}", id);
            throw new org.springframework.web.server.ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found");
        }

        LOGGER.info("Fetched book id={}", id);
        return book;
    }

    // CREATE book
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Book addBook(@Valid @RequestBody Book book) {
        Book saved = bookService.addBook(book);
        LOGGER.info("Created book id={} title={}", saved != null ? saved.getId() : null, book.getTitle());
        return saved;
    }

    // ADMIN-only endpoint
    @GetMapping("/admin")
    public String adminAccess() {
        LOGGER.info("Admin endpoint accessed");
        return "Admin access successful";
    }
}
