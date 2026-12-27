package com.prepai.dto.roadmap;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import java.time.Instant;
import java.util.List;

public record LearningRoadmapDto(
        Long id,
        String title,
        String targetRole,
        int durationDays,
        List<String> focusAreas,
        boolean active,
        int completedCount,
        int totalCount,
        int completionPercent,
        Instant createdAt,
        List<TopicItemDto> items
) {
    public record TopicItemDto(
            Long id,
            int dayNumber,
            String topicTitle,
            String category,
            String description,
            String resources,
            int estimatedMinutes,
            String status,
            String notes,
            Instant completedAt
    ) {}

    public record GenerateRoadmapRequest(
            @NotBlank String targetRole,
            @Min(3) @Max(30) int durationDays
    ) {}

    public record UpdateTopicStatusRequest(
            @NotBlank String status,
            String notes
    ) {}
}
