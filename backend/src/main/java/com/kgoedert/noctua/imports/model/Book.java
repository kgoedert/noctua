package com.kgoedert.noctua.imports.model;

import java.time.LocalDate;
import java.util.Set;

import com.kgoedert.noctua.imports.ReadingStatus;

import jakarta.persistence.Access;
import jakarta.persistence.AccessType;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;

@Entity
@Table(name = "books")
@Access(AccessType.FIELD)
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "books_seq")
    @SequenceGenerator(name = "books_seq", sequenceName = "books_seq", allocationSize = 50)
    @Column(name = "id")
    private Long id;

    @Column(name = "goodreads_id", unique = true)
    private String goodreadsId;

    @OneToMany(mappedBy = "book", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<BookAuthor> authors;

    @Column(name = "title")
    private String title;

    @Column(name = "isbn")
    private String isbn;

    @Column(name = "isbn_13")
    private String isbn13;

    @Column(name = "reading_status")
    @Enumerated(EnumType.STRING)
    private ReadingStatus readingStatus;

    @Column(name = "rating")
    private Float rating;

    @Column(name = "date_added")
    private LocalDate dateAdded;

    @Column(name = "date_read")
    private LocalDate dateRead;

    @Column(name = "read_count")
    private Integer readCount;

    public String getGoodreadsId() {
        return goodreadsId;
    }

    public void setAuthors(Set<BookAuthor> authors) {
        this.authors = authors;
    }

    public void setDateAdded(LocalDate dateAdded) {
        this.dateAdded = dateAdded;
    }

    public void setDateRead(LocalDate dateRead) {
        this.dateRead = dateRead;
    }

    public void setGoodreadsId(String goodreadsId) {
        this.goodreadsId = goodreadsId;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public void setIsbn13(String isbn13) {
        this.isbn13 = isbn13;
    }

    public void setRating(Float rating) {
        this.rating = rating;
    }

    public void setReadCount(Integer readCount) {
        this.readCount = readCount;
    }

    public void setReadingStatus(ReadingStatus readingStatus) {
        this.readingStatus = readingStatus;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Set<BookAuthor> getAuthors() {
        return authors;
    }

}
