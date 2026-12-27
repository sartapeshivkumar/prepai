package com.prepai.dto.analytics;

import java.util.List;

public record AnalyticsDto(
        long totalInterviewsCompleted,
        double averageInterviewScore,
        long codingProblemsSolved,
        long totalCodingProblems,
        double codingAccuracyPercent,
        int latestResumeScore,
        double communicationAvgScore,
        long roadmapCompletedTopics,
        long roadmapTotalTopics,
        List<TrendPoint> weeklyProgress,
        List<TrendPoint> monthlyProgress,
        List<CategoryScore> technicalSkills,
        List<CategoryScore> codingByCategory,
        List<String> strongTopics,
        List<String> weakTopics,
        List<String> recommendations
) {
    public record TrendPoint(String label, double interviewScore, double communicationScore, long codingSolved) {}
    public record CategoryScore(String category, double score, long attempts) {}
}
