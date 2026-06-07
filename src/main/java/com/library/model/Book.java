package com.library.model;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Represents a book in the library system.
 */
public class Book {

    private int id;
    private String title;
    private String author;
    private String isbn;
    private String genre;
    private double price;
    private int stock;
    private LocalDate publishedDate;

    public Book() {}

    public Book(int id, String title, String author, String isbn,
                String genre, double price, int stock, LocalDate publishedDate) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.isbn = isbn;
        this.genre = genre;
        this.price = price;
        this.stock = stock;
        this.publishedDate = publishedDate;
    }

    // Getters & Setters
    public int getId()                          { return id; }
    public void setId(int id)                   { this.id = id; }

    public String getTitle()                    { return title; }
    public void setTitle(String title)          { this.title = title; }

    public String getAuthor()                   { return author; }
    public void setAuthor(String author)        { this.author = author; }

    public String getIsbn()                     { return isbn; }
    public void setIsbn(String isbn)            { this.isbn = isbn; }

    public String getGenre()                    { return genre; }
    public void setGenre(String genre)          { this.genre = genre; }

    public double getPrice()                    { return price; }
    public void setPrice(double price)          { this.price = price; }

    public int getStock()                       { return stock; }
    public void setStock(int stock)             { this.stock = stock; }

    public LocalDate getPublishedDate()                         { return publishedDate; }
    public void setPublishedDate(LocalDate publishedDate)       { this.publishedDate = publishedDate; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Book)) return false;
        Book book = (Book) o;
        return id == book.id && Objects.equals(isbn, book.isbn);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, isbn);
    }

    @Override
    public String toString() {
        return String.format("Book{id=%d, title='%s', author='%s', isbn='%s', genre='%s', price=%.2f, stock=%d, published=%s}",
                id, title, author, isbn, genre, price, stock, publishedDate);
    }
}
