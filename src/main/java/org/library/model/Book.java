package org.library.model;

import java.time.LocalDate;

public class Book {

    private final long id;
    private final String title;
    private final String author;
    private final String isbn;
    private final int year;

    /** Reader id that currently holds the book; null if the book is free. */
    private Long readerId;

    private LocalDate dueDate;

    public Book(long id, String title, String author, String isbn, int year) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.isbn = isbn;
        this.year = year;
        this.readerId = null;
    }

    public long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public String getIsbn() {
        return isbn;
    }

    public int getYear() {
        return year;
    }

    public Long getReaderId() {
        return readerId;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    /** @return true if the book is held by a reader */
    public boolean isBorrowed() {
        return readerId != null;
    }

    public void borrowTo(long readerId, LocalDate dueDate) {
        this.readerId = readerId;
        this.dueDate = dueDate;
    }

    public void renewDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public void returnToFund() {
        this.readerId = null;
        this.dueDate = null;
    }

    @Override
    public String toString() {
        return "Book{id=" + id
                + ", title='" + title + '\''
                + ", author='" + author + '\''
                + ", isbn='" + isbn + '\''
                + ", year=" + year
                + ", readerId=" + readerId
                + ", dueDate=" + dueDate
                + '}';
    }
}
