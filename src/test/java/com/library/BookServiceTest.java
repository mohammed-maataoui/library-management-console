package com.library;

import com.library.model.Book;
import com.library.repository.InMemoryBookRepository;
import com.library.service.BookService;
import org.junit.jupiter.api.*;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for BookService — covers all CRUD operations and business-rule validations.
 */
@DisplayName("BookService — Unit Tests")
class BookServiceTest {

    private BookService service;

    @BeforeEach
    void setUp() {
        service = new BookService(new InMemoryBookRepository());
    }

    // ------------------------------------------------------------------ Helpers

    private Book buildBook(String title, String author, String isbn) {
        Book b = new Book();
        b.setTitle(title);
        b.setAuthor(author);
        b.setIsbn(isbn);
        b.setGenre("Fiction");
        b.setPrice(15.99);
        b.setStock(10);
        b.setPublishedDate(LocalDate.of(2020, 1, 1));
        return b;
    }

    // ------------------------------------------------------------------ CREATE

    @Test
    @DisplayName("addBook: valid book is saved and gets an auto-generated ID")
    void addBook_validBook_savedWithId() {
        Book saved = service.addBook(buildBook("Clean Code", "Robert Martin", "978-0132350884"));
        assertTrue(saved.getId() > 0, "ID should be auto-generated and positive");
        assertEquals("Clean Code", saved.getTitle());
    }

    @Test
    @DisplayName("addBook: duplicate ISBN is rejected")
    void addBook_duplicateIsbn_throwsException() {
        service.addBook(buildBook("Book A", "Author A", "ISBN-001"));
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> service.addBook(buildBook("Book B", "Author B", "ISBN-001")));
        assertTrue(ex.getMessage().contains("ISBN-001"));
    }

    @Test
    @DisplayName("addBook: blank title is rejected")
    void addBook_blankTitle_throwsException() {
        Book bad = buildBook("  ", "Author", "ISBN-X");
        assertThrows(IllegalArgumentException.class, () -> service.addBook(bad));
    }

    @Test
    @DisplayName("addBook: negative price is rejected")
    void addBook_negativePrice_throwsException() {
        Book bad = buildBook("Title", "Author", "ISBN-Y");
        bad.setPrice(-1.0);
        assertThrows(IllegalArgumentException.class, () -> service.addBook(bad));
    }

    // ------------------------------------------------------------------ READ

    @Test
    @DisplayName("getBookById: returns book when it exists")
    void getBookById_exists_returnsBook() {
        Book saved = service.addBook(buildBook("Dune", "Frank Herbert", "ISBN-DUNE"));
        assertTrue(service.getBookById(saved.getId()).isPresent());
    }

    @Test
    @DisplayName("getBookById: returns empty when ID is unknown")
    void getBookById_notFound_returnsEmpty() {
        assertTrue(service.getBookById(9999).isEmpty());
    }

    @Test
    @DisplayName("getAllBooks: returns all saved books")
    void getAllBooks_returnsSavedBooks() {
        service.addBook(buildBook("Book 1", "A", "ISBN-1"));
        service.addBook(buildBook("Book 2", "B", "ISBN-2"));
        assertEquals(2, service.getAllBooks().size());
    }

    @Test
    @DisplayName("searchBooks: finds books by partial title (case-insensitive)")
    void searchBooks_byTitle_returnsMatches() {
        service.addBook(buildBook("The Lord of the Rings", "Tolkien", "ISBN-LOTR"));
        service.addBook(buildBook("1984", "Orwell", "ISBN-1984"));

        List<Book> results = service.searchBooks("rings");
        assertEquals(1, results.size());
        assertEquals("The Lord of the Rings", results.get(0).getTitle());
    }

    @Test
    @DisplayName("searchBooks: empty keyword returns all books")
    void searchBooks_emptyKeyword_returnsAll() {
        service.addBook(buildBook("A", "X", "ISBN-A"));
        service.addBook(buildBook("B", "Y", "ISBN-B"));
        assertEquals(2, service.searchBooks("").size());
    }

    // ------------------------------------------------------------------ UPDATE

    @Test
    @DisplayName("updateBook: modifies an existing book")
    void updateBook_validChange_persisted() {
        Book saved = service.addBook(buildBook("Old Title", "Author", "ISBN-UPD"));
        saved.setTitle("New Title");
        Book updated = service.updateBook(saved);
        assertEquals("New Title", updated.getTitle());
        assertEquals("New Title", service.getBookById(saved.getId()).get().getTitle());
    }

    @Test
    @DisplayName("updateBook: non-existent ID throws exception")
    void updateBook_unknownId_throwsException() {
        Book ghost = buildBook("Ghost", "Nobody", "ISBN-GHOST");
        ghost.setId(9999);
        assertThrows(IllegalArgumentException.class, () -> service.updateBook(ghost));
    }

    // ------------------------------------------------------------------ DELETE

    @Test
    @DisplayName("deleteBook: removes the book from the library")
    void deleteBook_exists_removed() {
        Book saved = service.addBook(buildBook("To Delete", "Author", "ISBN-DEL"));
        int id = saved.getId();
        service.deleteBook(id);
        assertTrue(service.getBookById(id).isEmpty());
    }

    @Test
    @DisplayName("deleteBook: unknown ID throws exception")
    void deleteBook_notFound_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> service.deleteBook(9999));
    }

    // ------------------------------------------------------------------ COUNT

    @Test
    @DisplayName("getTotalBooks: returns accurate count after adds and deletes")
    void getTotalBooks_afterAddAndDelete_isAccurate() {
        assertEquals(0, service.getTotalBooks());
        Book b1 = service.addBook(buildBook("B1", "A1", "ISBN-C1"));
        service.addBook(buildBook("B2", "A2", "ISBN-C2"));
        assertEquals(2, service.getTotalBooks());
        service.deleteBook(b1.getId());
        assertEquals(1, service.getTotalBooks());
    }
}
