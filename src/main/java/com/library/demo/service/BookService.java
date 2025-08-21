package com.library.demo.service;

import com.library.demo.model.Book;
import com.library.demo.model.Borrower;
import com.library.demo.dto.BookCreateDto;
import com.library.demo.repository.BookRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class BookService {
    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    public Book registerBook(BookCreateDto dto) {
        // ISBN rule: Same ISBN => must have same title and author
        bookRepository.findFirstByIsbn(dto.isbn()).ifPresent(existing -> {
            if (!existing.getTitle().equals(dto.title()) || !existing.getAuthor().equals(dto.author())) {
                throw new IllegalArgumentException("Same ISBN must have same title and author");
            }
        });
        Book book = Book.builder()
                .isbn(dto.isbn().trim())
                .title(dto.title().trim())
                .author(dto.author().trim())
                .build();
        return bookRepository.save(book);
    }

    public List<Book> listBooks() {
        return bookRepository.findAll();
    }

    public Book getOrThrow(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Book not found"));
    }

    public Book borrow(Book book, Borrower borrower) {
        if (book.getCurrentBorrower() != null) {
            throw new IllegalStateException("Book already borrowed");
        }
        book.setCurrentBorrower(borrower);
        return bookRepository.save(book);
    }

    public Book returnBook(Book book) {
        if (book.getCurrentBorrower() == null) {
            throw new IllegalStateException("Book is not currently borrowed");
        }
        book.setCurrentBorrower(null);
        return bookRepository.save(book);
    }
}
