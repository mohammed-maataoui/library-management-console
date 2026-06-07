package com.library.repository;

import com.library.model.Book;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface defining all CRUD operations for books.
 * This abstraction allows swapping the data source without changing the rest of the app.
 */
public interface BookRepository {

    /**
     * Persist a new book and return it with its generated ID.
     */
    Book save(Book book);

    /**
     * Find a book by its unique identifier.
     */
    Optional<Book> findById(int id);

    /**
     * Find a book by its ISBN.
     */
    Optional<Book> findByIsbn(String isbn);

    /**
     * Return all books in the library.
     */
    List<Book> findAll();

    /**
     * Search books whose title OR author contains the given keyword (case-insensitive).
     */
    List<Book> search(String keyword);

    /**
     * Update an existing book. Returns the updated book, or empty if not found.
     */
    Optional<Book> update(Book book);

    /**
     * Delete a book by ID. Returns true if deleted, false if not found.
     */
    boolean deleteById(int id);

    /**
     * Return the total number of books stored.
     */
    int count();
}
