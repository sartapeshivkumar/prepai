package com.prepai.dto.profile;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

public record UpdateProfileRequest(
        @Size(min = 2, max = 120) String fullName,
        String targetJobRole,
        String experienceLevel,
        @Size(max = 1500) String bio,
        String skills,
        @Size(max = 200) String education,
        @Size(max = 255) String githubUrl,
        @Size(max = 255) String linkedinUrl,
        @Min(15) @Max(480) Integer dailyGoalMinutes,
        String themePreference
) {}
