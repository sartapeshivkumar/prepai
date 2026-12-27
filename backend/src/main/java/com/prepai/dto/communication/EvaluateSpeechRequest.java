package com.prepai.dto.communication;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;

public record EvaluateSpeechRequest(
        @NotBlank(message = "Question is required") String questionText,
        @NotBlank(message = "Transcript is required") @Size(min = 5, max = 10000) String transcript,
        Integer durationSeconds
) {
    public record CommunicationEvaluationDto(
            Long id,
            String questionText,
            String transcript,
            double overallScore,
            double structureScore,
            double relevanceScore,
            double fluencyIndicator,
            int wordCount,
            int fillerWordCount,
            List<String> fillerWordsDetected,
            Double wordsPerMinute,
            List<String> starComponentsPresent,
            List<String> grammarSuggestions,
            List<String> vocabularySuggestions,
            String improvedAnswer,
            String disclaimer,
            String aiMode
    ) {}
}
