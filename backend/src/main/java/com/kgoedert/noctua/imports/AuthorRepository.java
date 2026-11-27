package com.kgoedert.noctua.imports;

import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.kgoedert.noctua.imports.model.Author;

public interface AuthorRepository extends JpaRepository<Author, Long> {
    List<Author> findAllByNameIn(Collection<String> names);

    Author findByName(String authorName);
}
