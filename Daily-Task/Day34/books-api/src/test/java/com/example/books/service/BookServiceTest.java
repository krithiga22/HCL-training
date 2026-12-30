package com.example.books.service;

import com.example.books.model.Book;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BookServiceTest {

    @Test
    void shouldReturnEmptyListWhenNoBooksAdded() {
        // Arrange
        BookService service = new BookService();

        // Act
        List<Book> result = service.getAllBooks();

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void shouldReturnNullWhenSearchingEmptyList() {
        // Arrange
        BookService service = new BookService();

        // Act
        Book result = service.getBookById(1L);

        // Assert
        assertNull(result);
    }

    @Test
    void shouldAddAndRetrieveBooksWithSequentialIds() {
        // Arrange
        BookService service = new BookService();
        Book first = new Book(null, "Clean Code", "Robert Martin", 450.0);
        Book second = new Book();
        second.setTitle("Effective Java");
        second.setAuthor("Joshua Bloch");
        second.setPrice(550.0);

        // Act
        Book savedFirst = service.addBook(first);
        Book savedSecond = service.addBook(second);
        List<Book> allBooks = service.getAllBooks();

        // Assert
        assertEquals(1L, savedFirst.getId());
        assertEquals("Clean Code", savedFirst.getTitle());
        assertEquals("Robert Martin", savedFirst.getAuthor());
        assertEquals(450.0, savedFirst.getPrice());

        assertEquals(2L, savedSecond.getId());
        assertEquals("Effective Java", savedSecond.getTitle());
        assertEquals("Joshua Bloch", savedSecond.getAuthor());
        assertEquals(550.0, savedSecond.getPrice());

        assertEquals(2, allBooks.size());
        assertEquals(1L, allBooks.get(0).getId());
        assertEquals(2L, allBooks.get(1).getId());
    }

    @Test
    void shouldReturnMatchingBookWhenMultipleBooksExist() {
        // Arrange
        BookService service = new BookService();
        service.addBook(new Book(null, "Spring in Action", "Craig Walls", 600.0));
        service.addBook(new Book(null, "Java Concurrency", "Brian Goetz", 700.0));

        // Act
        Book found = service.getBookById(2L);

        // Assert
        assertNotNull(found);
        assertEquals(2L, found.getId());
        assertEquals("Java Concurrency", found.getTitle());
        assertEquals("Brian Goetz", found.getAuthor());
        assertEquals(700.0, found.getPrice());
    }

    @Test
    void shouldReturnNullWhenIdDoesNotExist() {
        // Arrange
        BookService service = new BookService();
        service.addBook(new Book(null, "Spring in Action", "Craig Walls", 600.0));

        // Act
        Book missing = service.getBookById(999L);

        // Assert
        assertNull(missing);
    }

    @Test
    void shouldReturnNullWhenIdIsNull() {
        // Arrange
        BookService service = new BookService();
        service.addBook(new Book(null, "Spring in Action", "Craig Walls", 600.0));

        // Act
        Book result = service.getBookById(null);

        // Assert
        assertNull(result);
    }

    @Test
    void shouldThrowNullPointerExceptionWhenAddingNullBook() {
        // Arrange
        BookService service = new BookService();

        // Act & Assert
        assertThrows(NullPointerException.class, () -> service.addBook(null));
        assertTrue(service.getAllBooks().isEmpty());
    }

    @Test
    void shouldAssignSequentialIdEvenIfCallerProvidesId() {
        // Arrange
        BookService service = new BookService();
        Book bookWithPresetId = new Book(99L, "Refactoring", "Martin Fowler", 650.0);

        // Act
        Book saved = service.addBook(bookWithPresetId);

        // Assert
        assertEquals(1L, saved.getId());
        assertNull(service.getBookById(99L));
        assertNotNull(service.getBookById(1L));
    }
}
