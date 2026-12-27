package com.prepai.dto.auth;

import java.time.Instant;

public record UserSummaryDto(
        Long id,
        String fullName,
        String email,
        String role,
        boolean active,
        Instant createdAt
) {}
