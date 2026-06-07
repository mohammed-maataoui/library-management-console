package com.library.ui;

import com.library.model.Book;
import com.library.service.BookService;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

/**
 * Console-based user interface for the Library Management System.
 * Reads user input from stdin and delegates all business logic to BookService.
 */
public class ConsoleUI {

    // ANSI colour codes for a nicer terminal experience
    private static final String RESET  = "\u001B[0m";
    private static final String BOLD   = "\u001B[1m";
    private static final String CYAN   = "\u001B[36m";
    private static final String GREEN  = "\u001B[32m";
    private static final String YELLOW = "\u001B[33m";
    private static final String RED    = "\u001B[31m";

    private final BookService service;
    private final Scanner scanner;

    public ConsoleUI(BookService service) {
        this.service = service;
        this.scanner = new Scanner(System.in);
    }

    // ------------------------------------------------------------------ MAIN LOOP

    public void run() {
        printBanner();
        seedDemoData();

        boolean running = true;
        while (running) {
            printMenu();
            String choice = readLine("Your choice").trim();
            System.out.println();
            switch (choice) {
                case "1" -> listAllBooks();
                case "2" -> searchBooks();
                case "3" -> viewBook();
                case "4" -> addBook();
                case "5" -> updateBook();
                case "6" -> deleteBook();
                case "0" -> running = false;
                default  -> warn("Invalid option. Please enter a number between 0 and 6.");
            }
        }
        System.out.println(CYAN + "\nGoodbye! Happy reading. 📚" + RESET);
    }

    // ------------------------------------------------------------------ MENU ITEMS

    private void listAllBooks() {
        List<Book> books = service.getAllBooks();
        if (books.isEmpty()) {
            info("The library is empty.");
            return;
        }
        header("All Books (" + books.size() + " total)");
        printTable(books);
    }

    private void searchBooks() {
        String keyword = readLine("Enter keyword (title / author / genre)");
        List<Book> results = service.searchBooks(keyword);
        if (results.isEmpty()) {
            info("No books found for \"" + keyword + "\".");
        } else {
            header("Search results for \"" + keyword + "\" — " + results.size() + " found");
            printTable(results);
        }
    }

    private void viewBook() {
        int id = readInt("Enter book ID");
        Optional<Book> opt = service.getBookById(id);
        if (opt.isEmpty()) {
            warn("No book found with ID " + id + ".");
            return;
        }
        Book b = opt.get();
        header("Book Details — ID " + b.getId());
        System.out.println("  Title      : " + b.getTitle());
        System.out.println("  Author     : " + b.getAuthor());
        System.out.println("  ISBN       : " + b.getIsbn());
        System.out.println("  Genre      : " + b.getGenre());
        System.out.printf( "  Price      : $%.2f%n", b.getPrice());
        System.out.println("  Stock      : " + b.getStock() + " copies");
        System.out.println("  Published  : " + (b.getPublishedDate() != null ? b.getPublishedDate() : "N/A"));
        System.out.println();
    }

    private void addBook() {
        header("Add New Book");
        Book book = new Book();
        book.setTitle(readLine("Title"));
        book.setAuthor(readLine("Author"));
        book.setIsbn(readLine("ISBN"));
        book.setGenre(readLine("Genre"));
        book.setPrice(readDouble("Price (e.g. 19.99)"));
        book.setStock(readInt("Stock quantity"));
        book.setPublishedDate(readDate("Published date (YYYY-MM-DD, or leave blank)"));

        try {
            Book saved = service.addBook(book);
            success("Book added successfully with ID " + saved.getId() + "!");
        } catch (IllegalArgumentException e) {
            warn(e.getMessage());
        }
    }

    private void updateBook() {
        header("Update Book");
        int id = readInt("Enter book ID to update");
        Optional<Book> opt = service.getBookById(id);
        if (opt.isEmpty()) {
            warn("No book found with ID " + id + ".");
            return;
        }

        Book book = opt.get();
        System.out.println(YELLOW + "  (Press ENTER to keep the current value)" + RESET);

        String title = readLine("Title [" + book.getTitle() + "]");
        if (!title.isBlank()) book.setTitle(title);

        String author = readLine("Author [" + book.getAuthor() + "]");
        if (!author.isBlank()) book.setAuthor(author);

        String isbn = readLine("ISBN [" + book.getIsbn() + "]");
        if (!isbn.isBlank()) book.setIsbn(isbn);

        String genre = readLine("Genre [" + book.getGenre() + "]");
        if (!genre.isBlank()) book.setGenre(genre);

        String priceStr = readLine(String.format("Price [%.2f]", book.getPrice()));
        if (!priceStr.isBlank()) {
            try { book.setPrice(Double.parseDouble(priceStr)); }
            catch (NumberFormatException e) { warn("Invalid price — keeping the old value."); }
        }

        String stockStr = readLine("Stock [" + book.getStock() + "]");
        if (!stockStr.isBlank()) {
            try { book.setStock(Integer.parseInt(stockStr)); }
            catch (NumberFormatException e) { warn("Invalid stock — keeping the old value."); }
        }

        try {
            service.updateBook(book);
            success("Book ID " + id + " updated successfully!");
        } catch (IllegalArgumentException e) {
            warn(e.getMessage());
        }
    }

    private void deleteBook() {
        header("Delete Book");
        int id = readInt("Enter book ID to delete");
        Optional<Book> opt = service.getBookById(id);
        if (opt.isEmpty()) {
            warn("No book found with ID " + id + ".");
            return;
        }
        System.out.println("  About to delete: " + opt.get().getTitle() + " by " + opt.get().getAuthor());
        String confirm = readLine("Are you sure? (yes/no)");
        if (!confirm.equalsIgnoreCase("yes")) {
            info("Deletion cancelled.");
            return;
        }
        try {
            service.deleteBook(id);
            success("Book ID " + id + " deleted.");
        } catch (IllegalArgumentException e) {
            warn(e.getMessage());
        }
    }

    // ------------------------------------------------------------------ DISPLAY HELPERS

    private void printBanner() {
        System.out.println(CYAN + BOLD);
        System.out.println("╔══════════════════════════════════════════════════╗");
        System.out.println("║        📚  LIBRARY MANAGEMENT SYSTEM  📚         ║");
        System.out.println("║           Java CRUD — Console Edition            ║");
        System.out.println("╚══════════════════════════════════════════════════╝");
        System.out.println(RESET);
    }

    private void printMenu() {
        System.out.println(CYAN + "─────────────────── MAIN MENU ───────────────────" + RESET);
        System.out.println("  1  →  List all books");
        System.out.println("  2  →  Search books");
        System.out.println("  3  →  View book details");
        System.out.println("  4  →  Add new book");
        System.out.println("  5  →  Update book");
        System.out.println("  6  →  Delete book");
        System.out.println("  0  →  Exit");
        System.out.println(CYAN + "─────────────────────────────────────────────────" + RESET);
    }

    private void printTable(List<Book> books) {
        String fmt = "%-5s %-35s %-22s %-15s %6s %5s%n";
        System.out.printf(BOLD + fmt + RESET,
                "ID", "Title", "Author", "Genre", "Price", "Stock");
        System.out.println("─".repeat(92));
        for (Book b : books) {
            System.out.printf(fmt,
                    b.getId(),
                    truncate(b.getTitle(), 34),
                    truncate(b.getAuthor(), 21),
                    truncate(b.getGenre(), 14),
                    String.format("$%.2f", b.getPrice()),
                    b.getStock());
        }
        System.out.println();
    }

    // ------------------------------------------------------------------ INPUT HELPERS

    private String readLine(String prompt) {
        System.out.print(CYAN + "  " + prompt + ": " + RESET);
        return scanner.nextLine();
    }

    private int readInt(String prompt) {
        while (true) {
            try { return Integer.parseInt(readLine(prompt).trim()); }
            catch (NumberFormatException e) { warn("Please enter a valid integer."); }
        }
    }

    private double readDouble(String prompt) {
        while (true) {
            try { return Double.parseDouble(readLine(prompt).trim()); }
            catch (NumberFormatException e) { warn("Please enter a valid number."); }
        }
    }

    private LocalDate readDate(String prompt) {
        String raw = readLine(prompt).trim();
        if (raw.isBlank()) return null;
        try { return LocalDate.parse(raw); }
        catch (DateTimeParseException e) {
            warn("Invalid date format — date set to null.");
            return null;
        }
    }

    // ------------------------------------------------------------------ MESSAGE HELPERS

    private void header(String text) {
        System.out.println(BOLD + CYAN + "\n  ── " + text + " ──" + RESET);
    }

    private void success(String text) {
        System.out.println(GREEN + "  ✔  " + text + RESET + "\n");
    }

    private void info(String text) {
        System.out.println(YELLOW + "  ℹ  " + text + RESET + "\n");
    }

    private void warn(String text) {
        System.out.println(RED + "  ✖  " + text + RESET + "\n");
    }

    private String truncate(String s, int max) {
        if (s == null) return "";
        return s.length() <= max ? s : s.substring(0, max - 1) + "…";
    }

    // ------------------------------------------------------------------ DEMO DATA

    private void seedDemoData() {
        String[][] data = {
            {"The Pragmatic Programmer", "David Thomas & Andrew Hunt", "978-0135957059", "Programming",   "45.99", "12", "2019-09-13"},
            {"Clean Code",              "Robert C. Martin",           "978-0132350884", "Programming",   "38.00", "7",  "2008-08-01"},
            {"1984",                    "George Orwell",              "978-0451524935", "Dystopian",     "12.99", "20", "1949-06-08"},
            {"Dune",                    "Frank Herbert",              "978-0441013593", "Science Fiction","14.50", "15", "1965-08-01"},
            {"Atomic Habits",           "James Clear",                "978-0735211292", "Self-Help",     "18.00", "30", "2018-10-16"},
        };
        for (String[] row : data) {
            Book b = new Book();
            b.setTitle(row[0]);
            b.setAuthor(row[1]);
            b.setIsbn(row[2]);
            b.setGenre(row[3]);
            b.setPrice(Double.parseDouble(row[4]));
            b.setStock(Integer.parseInt(row[5]));
            b.setPublishedDate(LocalDate.parse(row[6]));
            service.addBook(b);
        }
    }
}
