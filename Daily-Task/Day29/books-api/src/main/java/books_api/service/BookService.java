package books_api.service;

import books_api.model.Book;
import books_api.dto.BookPatchRequest;
import books_api.dto.BookRequest;
import books_api.dto.BookResponse;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.ArrayList;

@Service
public class BookService {

    private final Map<Long, Book> books = new LinkedHashMap<>();

    private Long nextId = 1L;

    // CREATE BOOK
    public BookResponse createBook(BookRequest request) {

        Long id = nextId++;

        Book book = new Book(
                id,
                request.getTitle(),
                request.getAuthorId(),
                request.getPrice()
        );

        books.put(id, book);

        return convertToResponse(book);
    }

    // GET ALL BOOKS
    public List<BookResponse> getAllBooks() {

        List<BookResponse> responses = new ArrayList<>();

        for (Book book : books.values()) {
            responses.add(convertToResponse(book));
        }

        return responses;
    }

    // GET BOOK BY ID
    public BookResponse getBookById(Long id) {

        Book book = books.get(id);

        if (book == null) {
            return null;
        }

        return convertToResponse(book);
    }

    // UPDATE BOOK
    public BookResponse updateBook(Long id, BookRequest request) {

        Book existingBook = books.get(id);

        if (existingBook == null) {
            return null;
        }

        existingBook.setTitle(request.getTitle());
        existingBook.setAuthorId(request.getAuthorId());
        existingBook.setPrice(request.getPrice());

        return convertToResponse(existingBook);
    }

    // PARTIAL UPDATE (PATCH) BOOK
    public BookResponse patchBook(Long id, BookPatchRequest request) {

        Book existingBook = books.get(id);

        if (existingBook == null) {
            return null;
        }

        if (request.getTitle() != null) {
            existingBook.setTitle(request.getTitle());
        }
        if (request.getAuthorId() != null) {
            existingBook.setAuthorId(request.getAuthorId());
        }
        if (request.getPrice() != null) {
            existingBook.setPrice(request.getPrice());
        }

        return convertToResponse(existingBook);
    }

    // DELETE BOOK
    public boolean deleteBook(Long id) {

        Book removedBook = books.remove(id);

        return removedBook != null;
    }

    // CONVERT MODEL TO RESPONSE DTO
    private BookResponse convertToResponse(Book book) {

        return new BookResponse(
                book.getId(),
                book.getTitle(),
                book.getAuthorId(),
                book.getPrice()
        );
    }

public List<BookResponse> searchBooks(String title, Long authorId) {

    List<BookResponse> results = new ArrayList<>();

    for (Book book : books.values()) {

        boolean titleMatches =
                title == null ||
                book.getTitle().toLowerCase()
                        .contains(title.toLowerCase());

        boolean authorMatches =
                authorId == null ||
                book.getAuthorId().equals(authorId);

        if (titleMatches && authorMatches) {
            results.add(convertToResponse(book));
        }
    }

    return results;
}

}
