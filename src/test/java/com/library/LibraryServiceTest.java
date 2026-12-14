package com.library;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LibraryServiceTest {
    private LibraryService library;

    @BeforeEach
    void setUp() {
        library = new LibraryService();
        library.addBook(new Book("B101", "Clean Code", "Robert C. Martin"));
        library.registerMember(new Member("M101", "Asha"));
    }

    @Test
    void addsAndFindsBook() {
        assertEquals("Clean Code", library.findBook("B101").getTitle());
    }

    @Test
    void issuesBookToRegisteredMember() {
        library.issueBook("B101", "M101");
        assertFalse(library.findBook("B101").isAvailable());
    }

    @Test
    void returnsIssuedBook() {
        library.issueBook("B101", "M101");
        library.returnBook("B101");
        assertTrue(library.findBook("B101").isAvailable());
    }

    @Test
    void rejectsDuplicateBookId() {
        assertThrows(IllegalArgumentException.class,
                () -> library.addBook(new Book("B101", "Another Book", "Author")));
    }

    @Test
    void rejectsUnknownMember() {
        assertThrows(IllegalArgumentException.class,
                () -> library.issueBook("B101", "UNKNOWN"));
    }

    @Test
    void rejectsIssuingUnavailableBook() {
        library.issueBook("B101", "M101");
        assertThrows(IllegalStateException.class,
                () -> library.issueBook("B101", "M101"));
    }
}
