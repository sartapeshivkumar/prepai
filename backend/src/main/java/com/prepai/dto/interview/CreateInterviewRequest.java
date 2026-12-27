package com.prepai.dto.interview;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record CreateInterviewRequest(
        @NotBlank(message = "Job role is required") String roleName,
        @NotBlank(message = "Experience level is required") String experienceLevel,
        @NotBlank(message = "Difficulty is required") String difficulty,
        @NotBlank(message = "Interview type is required") String interviewType,
        @Min(1) @Max(10) int questionCount
) {}
