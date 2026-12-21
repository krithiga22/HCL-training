package books_api.controller;

import books_api.dto.BookRequest;
import books_api.dto.BookResponse;
import books_api.service.BookService;
import books_api.dto.BookPatchRequest;

import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PatchMapping;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/books")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    // GET ALL BOOKS
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @GetMapping(produces = {
            MediaType.APPLICATION_JSON_VALUE,
            MediaType.APPLICATION_XML_VALUE
    })
    public ResponseEntity<List<BookResponse>> getAllBooks() {

        return ResponseEntity.ok(bookService.getAllBooks());
    }

    // GET BOOK BY ID
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @GetMapping(value = "/{id}", produces = {
            MediaType.APPLICATION_JSON_VALUE,
            MediaType.APPLICATION_XML_VALUE
    })
  public ResponseEntity<BookResponse> getBookById(
            @PathVariable Long id) {

        BookResponse book = bookService.getBookById(id);

        if (book == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(book);
    }

    // CREATE BOOK
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<BookResponse> createBook(
            @RequestBody BookRequest request) {

        BookResponse createdBook = bookService.createBook(request);

        URI location = URI.create("/api/v1/books/" + createdBook.getId());

        return ResponseEntity
                .created(location)
                .body(createdBook);
    }

    // UPDATE BOOK
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<BookResponse> updateBook(
            @PathVariable Long id,
            @RequestBody BookRequest request) {

        BookResponse updatedBook =
                bookService.updateBook(id, request);

        if (updatedBook == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(updatedBook);
    }

    // DELETE BOOK
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBook(
            @PathVariable Long id) {

        boolean deleted = bookService.deleteBook(id);

        if (!deleted) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }
    //PATCH
    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{id}")
public ResponseEntity<BookResponse> patchBook(
        @PathVariable Long id,
        @RequestBody BookPatchRequest request) {

    BookResponse updatedBook = bookService.patchBook(id, request);

    if (updatedBook == null) {
        return ResponseEntity.notFound().build();
    }

    return ResponseEntity.ok(updatedBook);
}

@PreAuthorize("hasAnyRole('USER', 'ADMIN')")
@GetMapping("/search")
public ResponseEntity<List<BookResponse>> searchBooks(
        @RequestParam(required = false) String title,
        @RequestParam(required = false) Long authorId) {

    return ResponseEntity.ok(
            bookService.searchBooks(title, authorId)
    );
}

}
