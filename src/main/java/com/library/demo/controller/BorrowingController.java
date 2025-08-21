package com.library.demo.controller;

import com.library.demo.model.Book;
import com.library.demo.model.Borrower;
import com.library.demo.service.BookService;
import com.library.demo.service.BorrowerService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/borrowings")
public class BorrowingController {
    private final BookService bookService;
    private final BorrowerService borrowerService;

    public BorrowingController(BookService bookService, BorrowerService borrowerService) {
        this.bookService = bookService;
        this.borrowerService = borrowerService;
    }

    @PostMapping("/borrow")
    @ResponseStatus(HttpStatus.OK)
    public Book borrow(@RequestParam Long bookId, @RequestParam Long borrowerId) {
        Book book = bookService.getOrThrow(bookId);
        Borrower borrower = borrowerService.getOrThrow(borrowerId);
        return bookService.borrow(book, borrower);
    }

    @PostMapping("/return")
    @ResponseStatus(HttpStatus.OK)
    public Book returnBook(@RequestParam Long bookId) {
        Book book = bookService.getOrThrow(bookId);
        return bookService.returnBook(book);
    }
}
