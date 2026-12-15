package edu.course.library.model;

import java.util.LinkedHashMap;
import java.util.Map;

public class BookStore {
    private final Map<String, Book> books = new LinkedHashMap<>();

    public void add(Book book) {
        if (books.putIfAbsent(book.id(), book) != null)
            throw new IllegalArgumentException("Duplicate book: " + book.id());
    }

    public Book get(String id) {
        Book book = books.get(id);
        if (book == null) throw new IllegalArgumentException("Unknown book: " + id);
        return book;
    }
}
