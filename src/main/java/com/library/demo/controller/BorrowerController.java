package com.library.demo.controller;

import com.library.demo.model.Borrower;
import com.library.demo.dto.BorrowerDto;
import com.library.demo.service.BorrowerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/borrowers")
public class BorrowerController {
    private final BorrowerService borrowerService;

    public BorrowerController(BorrowerService borrowerService) {
        this.borrowerService = borrowerService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Borrower register(@Valid @RequestBody BorrowerDto dto) {
        return borrowerService.register(dto);
    }
}
