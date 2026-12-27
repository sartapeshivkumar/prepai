package com.prepai.dto.interview;

import java.util.List;

public record AnswerEvaluationDto(
        Long answerId,
        Long questionId,
        String answerText,
        double score,
        List<String> strengths,
        List<String> weaknesses,
        List<String> improvementSuggestions,
        String idealAnswer,
        String grammarFeedback,
        Double fluencyScore,
        Double structureScore,
        String aiMode
) {}
