package com.prepai.dto.resume;

import java.time.Instant;
import java.util.List;

public record ResumeAnalysisDto(
        Long id,
        String fileName,
        Long fileSizeBytes,
        String extractedTextPreview,
        List<String> detectedSkills,
        List<String> missingSkills,
        String projectsSummary,
        String experienceSummary,
        List<String> improvementSuggestions,
        List<String> recommendedRoles,
        int compatibilityScore,
        Integer jdMatchScore,
        String jdText,
        List<String> jdMissingKeywords,
        String aiMode,
        Instant createdAt
) {}
