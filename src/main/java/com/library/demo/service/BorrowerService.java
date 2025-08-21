package com.library.demo.service;

import com.library.demo.model.Borrower;
import com.library.demo.dto.BorrowerDto;
import com.library.demo.repository.BorrowerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class BorrowerService {
    private final BorrowerRepository borrowerRepository;

    public BorrowerService(BorrowerRepository borrowerRepository) {
        this.borrowerRepository = borrowerRepository;
    }

    public Borrower register(BorrowerDto dto) {
        if (borrowerRepository.existsByEmailIgnoreCase(dto.email())) {
            throw new IllegalArgumentException("Email already registered");
        }
        Borrower b = Borrower.builder()
                .name(dto.name().trim())
                .email(dto.email().trim().toLowerCase())
                .build();
        return borrowerRepository.save(b);
    }

    public Borrower getOrThrow(Long id) {
        return borrowerRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Borrower not found"));
    }
}
