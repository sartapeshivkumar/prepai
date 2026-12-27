package com.prepai.dto.coding;

import java.time.Instant;
import java.util.List;

public record CodingProblemDto(
        Long id,
        String title,
        String slug,
        String difficulty,
        String category,
        String description,
        String constraintsText,
        List<ExampleCase> examples,
        String starterCode,
        String solutionHints,
        int testCaseCount,
        boolean solved,
        Instant createdAt
) {
    public record ExampleCase(String input, String output, String explanation) {}
}
