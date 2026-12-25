package com.example.books.service;

import com.example.books.model.Book;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class BookServiceTest {

    @Test
    void shouldAddAndRetrieveBooksWithSequentialIds() {
        BookService service = new BookService();
        Book first = new Book(null, "Clean Code", "Robert Martin", 450.0);
        Book second = new Book();
        second.setTitle("Effective Java");
        second.setAuthor("Joshua Bloch");
        second.setPrice(550.0);

        Book savedFirst = service.addBook(first);
        Book savedSecond = service.addBook(second);

        assertEquals(1L, savedFirst.getId());
        assertEquals(2L, savedSecond.getId());
        assertEquals("Clean Code", savedFirst.getTitle());
        assertEquals("Robert Martin", savedFirst.getAuthor());
        assertEquals(450.0, savedFirst.getPrice());

        List<Book> allBooks = service.getAllBooks();
        assertEquals(2, allBooks.size());
    }

    @Test
    void shouldReturnBookWhenIdExistsAndNullWhenMissing() {
        BookService service = new BookService();
        service.addBook(new Book(null, "Spring in Action", "Craig Walls", 600.0));

        Book found = service.getBookById(1L);
        assertNotNull(found);
        assertEquals("Spring in Action", found.getTitle());

        Book missing = service.getBookById(999L);
        assertNull(missing);
    }
}
