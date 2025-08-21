package com.library.demo.controller;

import com.library.demo.model.Book;
import com.library.demo.dto.BookCreateDto;
import com.library.demo.service.BookService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/books")
public class BookController {
    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Book register(@Valid @RequestBody BookCreateDto dto) {
        return bookService.registerBook(dto);
    }

    @GetMapping
    public List<Book> list() {
        return bookService.listBooks();
    }
}
