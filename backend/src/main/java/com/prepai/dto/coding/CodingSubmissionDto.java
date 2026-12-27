package com.prepai.dto.coding;

import java.time.Instant;
import java.util.List;

public record CodingSubmissionDto(
        Long id,
        Long problemId,
        String problemTitle,
        String language,
        String status,
        int passedTestCases,
        int totalTestCases,
        String executionOutput,
        String executionMode,
        Integer runtimeMs,
        Integer memoryKb,
        List<TestCaseResult> testResults,
        Instant submittedAt
) {
    public record TestCaseResult(int index, boolean passed, String inputPreview, String expectedOutput, String actualOutput) {}
}
