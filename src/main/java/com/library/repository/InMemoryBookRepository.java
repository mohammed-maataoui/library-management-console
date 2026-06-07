package com.library.repository;

import com.library.model.Book;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * In-memory implementation of BookRepository using a HashMap.
 * All data lives in RAM and is lost when the program exits.
 * Perfect for demos and unit tests — swap for a DB-backed impl in production.
 */
public class InMemoryBookRepository implements BookRepository {

    /** Auto-incrementing ID counter — thread-safe. */
    private final AtomicInteger idGenerator = new AtomicInteger(1);

    /** Primary store: bookId → Book. */
    private final Map<Integer, Book> store = new LinkedHashMap<>();

    // ------------------------------------------------------------------ CREATE

    @Override
    public Book save(Book book) {
        int newId = idGenerator.getAndIncrement();
        book.setId(newId);
        store.put(newId, book);
        return book;
    }

    // ------------------------------------------------------------------ READ

    @Override
    public Optional<Book> findById(int id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public Optional<Book> findByIsbn(String isbn) {
        if (isbn == null) return Optional.empty();
        return store.values().stream()
                .filter(b -> isbn.equalsIgnoreCase(b.getIsbn()))
                .findFirst();
    }

    @Override
    public List<Book> findAll() {
        return new ArrayList<>(store.values());
    }

    @Override
    public List<Book> search(String keyword) {
        if (keyword == null || keyword.isBlank()) return findAll();
        String lower = keyword.toLowerCase();
        return store.values().stream()
                .filter(b -> b.getTitle().toLowerCase().contains(lower)
                          || b.getAuthor().toLowerCase().contains(lower)
                          || b.getGenre().toLowerCase().contains(lower))
                .collect(Collectors.toList());
    }

    @Override
    public int count() {
        return store.size();
    }

    // ------------------------------------------------------------------ UPDATE

    @Override
    public Optional<Book> update(Book book) {
        if (!store.containsKey(book.getId())) return Optional.empty();
        store.put(book.getId(), book);
        return Optional.of(book);
    }

    // ------------------------------------------------------------------ DELETE

    @Override
    public boolean deleteById(int id) {
        return store.remove(id) != null;
    }
}
