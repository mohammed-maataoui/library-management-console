package com.library.service;

import com.library.model.Book;
import com.library.repository.BookRepository;

import java.util.List;
import java.util.Optional;

/**
 * Service layer — sits between the UI and the repository.
 * Holds all business rules: validation, duplicate ISBN checks, stock guards, etc.
 */
public class BookService {

    private final BookRepository repository;

    public BookService(BookRepository repository) {
        this.repository = repository;
    }

    // ------------------------------------------------------------------ CREATE

    /**
     * Add a new book to the library.
     *
     * @throws IllegalArgumentException if required fields are blank or ISBN already exists.
     */
    public Book addBook(Book book) {
        validateBook(book);
        if (repository.findByIsbn(book.getIsbn()).isPresent()) {
            throw new IllegalArgumentException("A book with ISBN \"" + book.getIsbn() + "\" already exists.");
        }
        return repository.save(book);
    }

    // ------------------------------------------------------------------ READ

    public Optional<Book> getBookById(int id) {
        return repository.findById(id);
    }

    public List<Book> getAllBooks() {
        return repository.findAll();
    }

    /**
     * Case-insensitive search across title, author, and genre.
     */
    public List<Book> searchBooks(String keyword) {
        return repository.search(keyword);
    }

    public int getTotalBooks() {
        return repository.count();
    }

    // ------------------------------------------------------------------ UPDATE

    /**
     * Update an existing book's data.
     *
     * @throws IllegalArgumentException if validation fails or ID not found.
     */
    public Book updateBook(Book book) {
        validateBook(book);

        // Make sure the new ISBN doesn't collide with a DIFFERENT book
        Optional<Book> sameIsbn = repository.findByIsbn(book.getIsbn());
        if (sameIsbn.isPresent() && sameIsbn.get().getId() != book.getId()) {
            throw new IllegalArgumentException("ISBN \"" + book.getIsbn() + "\" is already used by another book.");
        }

        return repository.update(book)
                .orElseThrow(() -> new IllegalArgumentException("No book found with ID " + book.getId()));
    }

    // ------------------------------------------------------------------ DELETE

    /**
     * Remove a book from the library.
     *
     * @throws IllegalArgumentException if the book does not exist.
     */
    public void deleteBook(int id) {
        if (!repository.deleteById(id)) {
            throw new IllegalArgumentException("No book found with ID " + id);
        }
    }

    // ------------------------------------------------------------------ HELPERS

    private void validateBook(Book book) {
        if (book == null)                                throw new IllegalArgumentException("Book cannot be null.");
        if (isBlank(book.getTitle()))                   throw new IllegalArgumentException("Title is required.");
        if (isBlank(book.getAuthor()))                  throw new IllegalArgumentException("Author is required.");
        if (isBlank(book.getIsbn()))                    throw new IllegalArgumentException("ISBN is required.");
        if (book.getPrice() < 0)                        throw new IllegalArgumentException("Price cannot be negative.");
        if (book.getStock() < 0)                        throw new IllegalArgumentException("Stock cannot be negative.");
    }

    private boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
