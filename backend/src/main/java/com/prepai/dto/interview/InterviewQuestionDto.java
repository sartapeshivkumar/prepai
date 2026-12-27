package com.prepai.dto.interview;

public record InterviewQuestionDto(
        Long id,
        int questionOrder,
        String technology,
        String roleName,
        String experienceLevel,
        String difficulty,
        String interviewType,
        String questionText,
        String sampleAnswer,
        String explanation,
        boolean bankQuestion,
        AnswerEvaluationDto evaluation
) {}
