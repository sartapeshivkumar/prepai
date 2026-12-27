package com.prepai.dto.resume;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CompareJdRequest(
        @NotBlank(message = "Job description text is required")
        @Size(min = 20, max = 15000, message = "Job description must be at least 20 characters")
        String jobDescription
) {}
