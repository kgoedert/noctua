package com.kgoedert.noctua.python.model;

import java.time.LocalDate;
import java.util.List;

public record GoodreadsBook(String goodreadsId, String title, List<String> authors, String isbn, String isbn13,
                String readingStatus, Float rating, LocalDate dateAdded, LocalDate dateRead, Integer readCount) {

}
