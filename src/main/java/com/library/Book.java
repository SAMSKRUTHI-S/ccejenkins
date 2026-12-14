package com.library;

public class Book {
    private final String id;
    private final String title;
    private final String author;
    private boolean available = true;

    public Book(String id, String title, String author) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Book ID required");
        }
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title required");
        }
        if (author == null || author.isBlank()) {
            throw new IllegalArgumentException("Author required");
        }
        this.id = id;
        this.title = title;
        this.author = author;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public boolean isAvailable() { return available; }

    void setAvailable(boolean available) {
        this.available = available;
    }
}
