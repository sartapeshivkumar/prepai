package com.prepai.dto.profile;

import java.util.List;

public record UserProfileDto(
        Long userId,
        String fullName,
        String email,
        String role,
        String targetJobRole,
        String experienceLevel,
        String bio,
        List<String> skills,
        String education,
        String githubUrl,
        String linkedinUrl,
        int dailyGoalMinutes,
        String themePreference,
        String aiMode
) {}
