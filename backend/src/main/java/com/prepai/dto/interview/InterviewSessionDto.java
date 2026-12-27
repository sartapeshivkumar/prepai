package com.prepai.dto.interview;

import java.time.Instant;
import java.util.List;

public record InterviewSessionDto(
        Long id,
        String roleName,
        String experienceLevel,
        String difficulty,
        String interviewType,
        int totalQuestions,
        int answeredQuestions,
        Double averageScore,
        String status,
        String summaryFeedback,
        String aiMode,
        Instant createdAt,
        Instant completedAt,
        List<InterviewQuestionDto> questions
) {}
