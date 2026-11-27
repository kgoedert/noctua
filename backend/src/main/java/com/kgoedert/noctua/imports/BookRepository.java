package com.kgoedert.noctua.imports;

import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.kgoedert.noctua.imports.model.Book;

public interface BookRepository extends JpaRepository<Book, Long> {
    List<Book> findAllByGoodreadsIdIn(Collection<String> goodreadsIds);
}
