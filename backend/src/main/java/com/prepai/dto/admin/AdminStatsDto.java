package com.prepai.dto.admin;

import jakarta.validation.constraints.NotBlank;
import java.time.Instant;
import java.util.List;

public record AdminStatsDto(
        long totalUsers,
        long activeUsers,
        long totalInterviews,
        long completedInterviews,
        double averagePlatformScore,
        long totalBankQuestions,
        long totalCodingProblems,
        long totalCodingSubmissions,
        long acceptedSubmissions,
        long totalResumesAnalyzed,
        List<RoleBreakdown> interviewsByRole,
        List<DifficultyBreakdown> submissionsByStatus
) {
    public record RoleBreakdown(String role, long count) {}
    public record DifficultyBreakdown(String label, long count) {}

    public record AdminUserDto(
            Long id,
            String fullName,
            String email,
            String role,
            boolean active,
            long interviewsCompleted,
            long problemsSolved,
            Instant createdAt
    ) {}

    public record UpdateUserRequest(
            String role,
            Boolean active
    ) {}

    public record CreateQuestionBankRequest(
            @NotBlank String technology,
            String roleName,
            String experienceLevel,
            @NotBlank String difficulty,
            @NotBlank String interviewType,
            @NotBlank String questionText,
            String sampleAnswer,
            String explanation
    ) {}
}
