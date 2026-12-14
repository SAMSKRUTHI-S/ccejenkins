package com.library;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LibraryService {
    private final Map<String, Book> books = new HashMap<>();
    private final Map<String, Member> members = new HashMap<>();

    public void addBook(Book book) {
        if (book == null) {
            throw new IllegalArgumentException("Book required");
        }
        if (books.putIfAbsent(book.getId(), book) != null) {
            throw new IllegalArgumentException("Book ID already exists");
        }
    }

    public void registerMember(Member member) {
        if (member == null) {
            throw new IllegalArgumentException("Member required");
        }
        if (members.putIfAbsent(member.getId(), member) != null) {
            throw new IllegalArgumentException("Member ID already exists");
        }
    }

    public void issueBook(String bookId, String memberId) {
        Book book = books.get(bookId);
        if (book == null) {
            throw new IllegalArgumentException("Book not found");
        }
        if (!members.containsKey(memberId)) {
            throw new IllegalArgumentException("Member not found");
        }
        if (!book.isAvailable()) {
            throw new IllegalStateException("Book already issued");
        }
        book.setAvailable(false);
    }

    public void returnBook(String bookId) {
        Book book = books.get(bookId);
        if (book == null) {
            throw new IllegalArgumentException("Book not found");
        }
        if (book.isAvailable()) {
            throw new IllegalStateException("Book was not issued");
        }
        book.setAvailable(true);
    }

    public Book findBook(String bookId) {
        return books.get(bookId);
    }

    public Collection<Book> getBooks() {
        return List.copyOf(books.values());
    }
}
