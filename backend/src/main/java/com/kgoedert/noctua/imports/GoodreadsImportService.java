package com.kgoedert.noctua.imports;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.kgoedert.noctua.imports.model.Author;
import com.kgoedert.noctua.imports.model.Book;
import com.kgoedert.noctua.imports.model.BookAuthor;
import com.kgoedert.noctua.python.PythonClient;
import com.kgoedert.noctua.python.model.GoodreadsBook;
import com.kgoedert.noctua.python.model.GoodreadsImportResult;

@Service
public class GoodreadsImportService {
    private final PythonClient pythonClient;
    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;
    private static final Logger logger = LoggerFactory.getLogger(GoodreadsImportService.class);

    public GoodreadsImportService(PythonClient pythonClient, BookRepository bookRepository,
            com.kgoedert.noctua.imports.AuthorRepository authorRepository) {
        this.pythonClient = pythonClient;
        this.bookRepository = bookRepository;
        this.authorRepository = authorRepository;
    }

    @Transactional
    public GoodreadsPersistenceResult importGoodreadsData(MultipartFile data) {
        logger.info("Starting the import of data from goodreads using the file {}.", data.getOriginalFilename());
        Map<String, Author> persistedAuthors = new HashMap<>();
        GoodreadsImportResult pythonData = this.pythonClient.importGoodreadsData(data);

        List<GoodreadsBook> booksToImport = removeBooksThatShouldNotBeImported(pythonData);
        List<String> allGoodreadsIdsFromImport = booksToImport.stream().map(GoodreadsBook::goodreadsId).toList();
        Set<String> allByGoodreadsIdAlreadyInDatabase = bookRepository
                .findAllByGoodreadsIdIn(allGoodreadsIdsFromImport).stream().map(Book::getGoodreadsId)
                .collect(Collectors.toSet());
        Set<String> allImportedAuthors = booksToImport.stream().flatMap(book -> book.authors().stream())
                .collect(Collectors.toSet());
        this.buildPersistedAuthors(this.authorRepository.findAllByNameIn(allImportedAuthors), persistedAuthors);

        GoodreadsPersistenceResult result = this.createBooks(booksToImport, allByGoodreadsIdAlreadyInDatabase,
                persistedAuthors, pythonData.rejectedRecords(), allByGoodreadsIdAlreadyInDatabase.size());

        logger.info("Import of data from goodreads finished. {} books imported, {} books skipped, {} books rejected.",
                result.imported(), result.skipped(), result.rejected());

        return result;
    }

    private void buildPersistedAuthors(List<Author> allAuthors, Map<String, Author> persistedAuthors) {
        for (Author author : allAuthors) {
            persistedAuthors.put(author.getName(), author);
        }
    }

    private List<GoodreadsBook> removeBooksThatShouldNotBeImported(GoodreadsImportResult result) {
        List<GoodreadsBook> readOrCurrentlyReadingBooks = new ArrayList<>();
        List<GoodreadsBook> shouldBeImported = new ArrayList<>();

        Set<String> goodreadsIds = new HashSet<>();

        for (GoodreadsBook book : result.books()) {
            if (!"to-read".equals(book.readingStatus())) {
                readOrCurrentlyReadingBooks.add(book);
            }
        }

        for (GoodreadsBook book : readOrCurrentlyReadingBooks) {
            if (!goodreadsIds.contains(book.goodreadsId())) {
                goodreadsIds.add(book.goodreadsId());
                shouldBeImported.add(book);
            }
        }

        return shouldBeImported;
    }

    private GoodreadsPersistenceResult createBooks(List<GoodreadsBook> allBooks,
            Set<String> allByGoodreadsIdAlreadyInDatabase,
            Map<String, Author> persistedAuthors, int rejectedRecords, int skippedRecords) {

        int importedRecords = 0;

        for (GoodreadsBook gb : allBooks) {
            if (!allByGoodreadsIdAlreadyInDatabase.contains(gb.goodreadsId())) {
                ReadingStatus readingStatus = convertReadingStatus(gb.readingStatus());
                if (readingStatus == null) {
                    skippedRecords++;
                    continue;
                }

                Book book = new Book();
                book.setDateAdded(gb.dateAdded());
                book.setDateRead(gb.dateRead());
                book.setGoodreadsId(gb.goodreadsId());
                book.setIsbn(gb.isbn());
                book.setIsbn13(gb.isbn13());
                book.setRating(gb.rating());
                book.setReadCount(gb.readCount());
                book.setTitle(gb.title());
                book.setAuthors(this.createAuthors(book, gb, persistedAuthors));
                book.setReadingStatus(readingStatus);

                this.bookRepository.save(book);
                importedRecords++;
            }
        }

        return new GoodreadsPersistenceResult(importedRecords, skippedRecords, rejectedRecords);
    }

    private Set<BookAuthor> createAuthors(Book book, GoodreadsBook gb, Map<String, Author> persistedAuthors) {
        Set<BookAuthor> bookAuthors = new HashSet<>();

        for (int i = 0; i < gb.authors().size(); i++) {
            Author author = persistedAuthors.get(gb.authors().get(i));

            if (author == null) {
                author = new Author();
                author.setName(gb.authors().get(i));

                author = this.authorRepository.save(author);

                persistedAuthors.put(author.getName(), author);
            }

            BookAuthor bookAuthor = new BookAuthor();
            bookAuthor.setAuthor(author);

            bookAuthor.setBook(book);
            bookAuthors.add(bookAuthor);

            bookAuthor.setAuthorOrder(i);
        }

        return bookAuthors;
    }

    private ReadingStatus convertReadingStatus(String readingStatus) {
        return switch (readingStatus) {
            case "currently-reading" -> ReadingStatus.CURRENTLY_READING;
            case "read" -> ReadingStatus.READ;
            default -> null;
        };
    }

}