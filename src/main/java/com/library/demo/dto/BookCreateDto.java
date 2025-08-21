package com.library.demo.dto;

import jakarta.validation.constraints.NotBlank;

public record BookCreateDto(
        @NotBlank String isbn,
        @NotBlank String title,
        @NotBlank String author
) {}
