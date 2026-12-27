package com.prepai.dto.coding;

import jakarta.validation.constraints.NotBlank;

public record RunCodeRequest(
        @NotBlank(message = "Code cannot be empty") String sourceCode,
        String language,
        String customInput
) {}
