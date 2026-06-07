package com.library;

import com.library.repository.BookRepository;
import com.library.repository.InMemoryBookRepository;
import com.library.service.BookService;
import com.library.ui.ConsoleUI;

/**
 * Application entry point.
 *
 * Dependency wiring is done manually here (no framework needed for a focused demo):
 *   Repository → Service → UI
 */
public class Main {

    public static void main(String[] args) {
        BookRepository repository = new InMemoryBookRepository();
        BookService    service    = new BookService(repository);
        ConsoleUI      ui         = new ConsoleUI(service);

        ui.run();
    }
}
