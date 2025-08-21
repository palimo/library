package com.library.demo.service;

import com.library.demo.dto.BorrowerDto;
import com.library.demo.model.Borrower;
import com.library.demo.repository.BorrowerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BorrowerServiceTest {

    private BorrowerRepository borrowerRepository;
    private BorrowerService borrowerService;

    @BeforeEach
    void setUp() {
        borrowerRepository = Mockito.mock(BorrowerRepository.class);
        borrowerService = new BorrowerService(borrowerRepository);
    }

    @Test
    @DisplayName("register should normalize and save borrower when email not taken")
    void register_success_normalizesAndSaves() {
        // given
        BorrowerDto dto = new BorrowerDto("  John Doe  ", "  JOHN@EXAMPLE.com  ");
        when(borrowerRepository.existsByEmailIgnoreCase("  JOHN@EXAMPLE.com  ")).thenReturn(false);
        when(borrowerRepository.save(any(Borrower.class))).thenAnswer(inv -> {
            Borrower b = inv.getArgument(0);
            b.setId(1L);
            return b;
        });

        // when
        Borrower saved = borrowerService.register(dto);

        // then
        assertNotNull(saved.getId());
        assertEquals("John Doe", saved.getName());
        assertEquals("john@example.com", saved.getEmail());

        ArgumentCaptor<Borrower> captor = ArgumentCaptor.forClass(Borrower.class);
        verify(borrowerRepository).save(captor.capture());
        Borrower toSave = captor.getValue();
        assertEquals("John Doe", toSave.getName());
        assertEquals("john@example.com", toSave.getEmail());
    }

    @Test
    @DisplayName("register should throw when email already exists (case-insensitive)")
    void register_duplicateEmail_throws() {
        // given
        BorrowerDto dto = new BorrowerDto("Jane", "jane@ex.com");
        when(borrowerRepository.existsByEmailIgnoreCase("jane@ex.com")).thenReturn(true);

        // expect
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> borrowerService.register(dto));
        assertTrue(ex.getMessage().toLowerCase().contains("email"));
        verify(borrowerRepository, never()).save(any());
    }

    @Test
    @DisplayName("getOrThrow returns borrower when present, otherwise throws")
    void getOrThrow_behaviour() {
        when(borrowerRepository.findById(1L)).thenReturn(Optional.of(Borrower.builder().id(1L).name("A").email("a@a.com").build()));
        when(borrowerRepository.findById(2L)).thenReturn(Optional.empty());

        assertNotNull(borrowerService.getOrThrow(1L));
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> borrowerService.getOrThrow(2L));
        assertTrue(ex.getMessage().toLowerCase().contains("not found"));
    }
}
