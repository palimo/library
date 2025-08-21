package com.library.demo.service;

import com.library.demo.dto.BookCreateDto;
import com.library.demo.model.Book;
import com.library.demo.model.Borrower;
import com.library.demo.repository.BookRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BookServiceTest {

    private BookRepository bookRepository;
    private BookService bookService;

    @BeforeEach
    void setUp() {
        bookRepository = Mockito.mock(BookRepository.class);
        bookService = new BookService(bookRepository);
    }

    @Test
    @DisplayName("registerBook allows consistent copies for same ISBN")
    void registerBook_consistentIsbn_ok() {
        // given
        BookCreateDto first = new BookCreateDto("978", "Title", "Author");
        when(bookRepository.findFirstByIsbn("978")).thenReturn(Optional.empty());
        when(bookRepository.save(any(Book.class))).thenAnswer(inv -> {
            Book b = inv.getArgument(0);
            b.setId(100L);
            return b;
        });

        Book saved = bookService.registerBook(first);
        assertEquals(100L, saved.getId());

        // now second copy with same ISBN and consistent title/author
        BookCreateDto second = new BookCreateDto("978", "Title", "Author");
        when(bookRepository.findFirstByIsbn("978")).thenReturn(Optional.of(saved));
        when(bookRepository.save(any(Book.class))).thenAnswer(inv -> inv.getArgument(0));

        Book saved2 = bookService.registerBook(second);
        assertNotNull(saved2);
        assertEquals("978", saved2.getIsbn());
    }

    @Test
    @DisplayName("registerBook rejects same ISBN with different title or author")
    void registerBook_inconsistentIsbn_throws() {
        Book existing = Book.builder().id(1L).isbn("X").title("T").author("A").build();
        when(bookRepository.findFirstByIsbn("X")).thenReturn(Optional.of(existing));

        BookCreateDto bad = new BookCreateDto("X", "Other Title", "A");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> bookService.registerBook(bad));
        assertTrue(ex.getMessage().toLowerCase().contains("same isbn"));
    }

    @Test
    @DisplayName("borrow sets current borrower when available, rejects when already borrowed")
    void borrow_behaviour() {
        Borrower borrower = Borrower.builder().id(10L).name("B").email("b@b.com").build();
        Book available = Book.builder().id(5L).isbn("I").title("T").author("A").build();
        when(bookRepository.save(any(Book.class))).thenAnswer(inv -> inv.getArgument(0));

        Book afterBorrow = bookService.borrow(available, borrower);
        assertEquals(borrower, afterBorrow.getCurrentBorrower());

        Book alreadyBorrowed = Book.builder().id(6L).isbn("I").title("T").author("A").currentBorrower(borrower).build();
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> bookService.borrow(alreadyBorrowed, borrower));
        assertTrue(ex.getMessage().toLowerCase().contains("already"));
    }

    @Test
    @DisplayName("returnBook clears current borrower when borrowed, rejects when not borrowed")
    void return_behaviour() {
        Borrower borrower = Borrower.builder().id(10L).name("B").email("b@b.com").build();
        Book borrowed = Book.builder().id(7L).isbn("I").title("T").author("A").currentBorrower(borrower).build();
        when(bookRepository.save(any(Book.class))).thenAnswer(inv -> inv.getArgument(0));

        Book afterReturn = bookService.returnBook(borrowed);
        assertNull(afterReturn.getCurrentBorrower());

        Book notBorrowed = Book.builder().id(8L).isbn("I").title("T").author("A").build();
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> bookService.returnBook(notBorrowed));
        assertTrue(ex.getMessage().toLowerCase().contains("not currently borrowed"));
    }
}
