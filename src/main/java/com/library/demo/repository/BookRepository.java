package com.library.demo.repository;

import com.library.demo.model.Book;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BookRepository extends JpaRepository<Book, Long> {
    List<Book> findByIsbn(String isbn);
    Optional<Book> findFirstByIsbn(String isbn);
    boolean existsByIdAndCurrentBorrowerIsNotNull(Long id);
}
