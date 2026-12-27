package com.prepai.dto.coding;

import jakarta.validation.constraints.NotBlank;

public record CreateCodingProblemRequest(
        @NotBlank String title,
        @NotBlank String difficulty,
        @NotBlank String category,
        @NotBlank String description,
        String constraintsText,
        String examplesJson,
        @NotBlank String starterCode,
        String solutionHints,
        @NotBlank String testCasesJson,
        String expectedKeywords
) {}
