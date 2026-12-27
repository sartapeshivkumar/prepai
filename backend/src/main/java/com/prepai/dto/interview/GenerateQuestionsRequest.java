package com.prepai.dto.interview;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record GenerateQuestionsRequest(
        @NotBlank(message = "Technology is required") String technology,
        String roleName,
        String experienceLevel,
        String difficulty,
        @Min(1) @Max(10) int count
) {}
