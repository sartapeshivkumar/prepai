package com.prepai.dto.auth;

public record AuthResponse(
        String token,
        String tokenType,
        UserSummaryDto user,
        String aiMode
) {}
