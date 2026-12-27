package com.prepai.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.prepai.dto.coding.CodingProblemDto;
import com.prepai.dto.coding.CodingSubmissionDto;
import com.prepai.dto.coding.RunCodeRequest;
import com.prepai.entity.CodingProblem;
import com.prepai.entity.CodingSubmission;
import com.prepai.entity.User;
import com.prepai.exception.ResourceNotFoundException;
import com.prepai.repository.CodingProblemRepository;
import com.prepai.repository.CodingSubmissionRepository;
import com.prepai.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * Coding Practice Service using a clearly labeled MOCK_SANDBOX execution engine.
 * IMPORTANT: Never executes arbitrary user-submitted code inside the Spring Boot JVM.
 * Replace evaluateWithMockSandbox() with a sandboxed container runner (e.g., Judge0) for live code execution.
 */
@Service
public class CodingService {

    private final CodingProblemRepository problemRepository;
    private final CodingSubmissionRepository submissionRepository;
    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;

    public CodingService(CodingProblemRepository problemRepository,
                         CodingSubmissionRepository submissionRepository,
                         UserRepository userRepository,
                         ObjectMapper objectMapper) {
        this.problemRepository = problemRepository;
        this.submissionRepository = submissionRepository;
        this.userRepository = userRepository;
        this.objectMapper = objectMapper;
    }

    public List<CodingProblemDto> listProblems(Long userId, String difficulty, String category) {
        Set<Long> solvedIds = new HashSet<>();
        submissionRepository.findByUserIdOrderBySubmittedAtDesc(userId).forEach(s -> {
            if ("ACCEPTED".equals(s.getStatus())) solvedIds.add(s.getProblem().getId());
        });

        return problemRepository.findAllByOrderByDifficultyAscTitleAsc().stream()
                .filter(p -> difficulty == null || difficulty.isBlank() || "All".equalsIgnoreCase(difficulty)
                        || p.getDifficulty().equalsIgnoreCase(difficulty))
                .filter(p -> category == null || category.isBlank() || "All".equalsIgnoreCase(category)
                        || p.getCategory().equalsIgnoreCase(category))
                .map(p -> toProblemDto(p, solvedIds.contains(p.getId())))
                .toList();
    }

    public CodingProblemDto getProblem(Long userId, Long problemId) {
        CodingProblem p = problemRepository.findById(problemId)
                .orElseThrow(() -> new ResourceNotFoundException("Coding problem not found"));
        boolean solved = submissionRepository.findByUserIdAndProblemIdOrderBySubmittedAtDesc(userId, problemId)
                .stream().anyMatch(s -> "ACCEPTED".equals(s.getStatus()));
        return toProblemDto(p, solved);
    }

    public CodingSubmissionDto runCustom(Long userId, Long problemId, RunCodeRequest req) {
        CodingProblem problem = problemRepository.findById(problemId)
                .orElseThrow(() -> new ResourceNotFoundException("Coding problem not found"));

        EvaluationResult eval = evaluateWithMockSandbox(problem, req.sourceCode(), req.customInput(), false);
        return new CodingSubmissionDto(
                null,
                problem.getId(),
                problem.getTitle(),
                req.language() == null ? "JAVA" : req.language().toUpperCase(Locale.ROOT),
                eval.status(),
                eval.passed(),
                eval.total(),
                eval.output(),
                "MOCK_SANDBOX",
                eval.runtimeMs(),
                eval.memoryKb(),
                eval.testResults(),
                null
        );
    }

    @Transactional
    public CodingSubmissionDto submitSolution(Long userId, Long problemId, RunCodeRequest req) {
        CodingProblem problem = problemRepository.findById(problemId)
                .orElseThrow(() -> new ResourceNotFoundException("Coding problem not found"));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        EvaluationResult eval = evaluateWithMockSandbox(problem, req.sourceCode(), req.customInput(), true);

        CodingSubmission sub = new CodingSubmission();
        sub.setProblem(problem);
        sub.setUser(user);
        sub.setLanguage(req.language() == null ? "JAVA" : req.language().toUpperCase(Locale.ROOT));
        sub.setSourceCode(req.sourceCode());
        sub.setCustomInput(req.customInput());
        sub.setStatus(eval.status());
        sub.setPassedTestCases(eval.passed());
        sub.setTotalTestCases(eval.total());
        sub.setExecutionOutput(eval.output());
        sub.setExecutionMode("MOCK_SANDBOX");
        sub.setRuntimeMs(eval.runtimeMs());
        sub.setMemoryKb(eval.memoryKb());
        sub = submissionRepository.save(sub);

        return new CodingSubmissionDto(
                sub.getId(),
                problem.getId(),
                problem.getTitle(),
                sub.getLanguage(),
                sub.getStatus(),
                sub.getPassedTestCases(),
                sub.getTotalTestCases(),
                sub.getExecutionOutput(),
                sub.getExecutionMode(),
                sub.getRuntimeMs(),
                sub.getMemoryKb(),
                eval.testResults(),
                sub.getSubmittedAt()
        );
    }

    public List<CodingSubmissionDto> listUserSubmissions(Long userId, Long problemId) {
        List<CodingSubmission> list = problemId == null
                ? submissionRepository.findByUserIdOrderBySubmittedAtDesc(userId)
                : submissionRepository.findByUserIdAndProblemIdOrderBySubmittedAtDesc(userId, problemId);
        return list.stream().map(s -> new CodingSubmissionDto(
                s.getId(),
                s.getProblem().getId(),
                s.getProblem().getTitle(),
                s.getLanguage(),
                s.getStatus(),
                s.getPassedTestCases(),
                s.getTotalTestCases(),
                s.getExecutionOutput(),
                s.getExecutionMode(),
                s.getRuntimeMs(),
                s.getMemoryKb(),
                List.of(),
                s.getSubmittedAt()
        )).toList();
    }

    private record EvaluationResult(
            String status,
            int passed,
            int total,
            String output,
            int runtimeMs,
            int memoryKb,
            List<CodingSubmissionDto.TestCaseResult> testResults
    ) {}

    private EvaluationResult evaluateWithMockSandbox(CodingProblem problem, String sourceCode, String customInput, boolean fullSuite) {
        String code = sourceCode == null ? "" : sourceCode.trim();
        List<CodingSubmissionDto.TestCaseResult> testCases = parseTestCases(problem.getTestCasesJson());
        int total = fullSuite ? testCases.size() : Math.min(1, Math.max(1, testCases.size()));

        // Basic static syntax checks (NO code execution on JVM)
        if (code.length() < 20) {
            return new EvaluationResult("COMPILATION_ERROR", 0, total,
                    "[MOCK_SANDBOX] Error: Solution appears empty or too short. Implement the method body and try again.",
                    0, 0, List.of());
        }
        long openBraces = code.chars().filter(c -> c == '{').count();
        long closeBraces = code.chars().filter(c -> c == '}').count();
        if (openBraces == 0 || openBraces != closeBraces) {
            return new EvaluationResult("COMPILATION_ERROR", 0, total,
                    "[MOCK_SANDBOX] Syntax check failed: mismatched braces ('{' count = " + openBraces + ", '}' count = " + closeBraces + ").",
                    0, 0, List.of());
        }
        if (!code.contains("return")) {
            return new EvaluationResult("WRONG_ANSWER", 0, total,
                    "[MOCK_SANDBOX] No 'return' statement detected. Make sure your method returns the computed result.",
                    4, 38400, List.of());
        }

        // Check expected solution structure keywords (heuristic mock judge)
        String lower = code.toLowerCase(Locale.ROOT);
        List<String> keywords = problem.getExpectedKeywords() == null ? List.of()
                : Arrays.stream(problem.getExpectedKeywords().split(",")).map(String::trim).filter(s -> !s.isEmpty()).toList();

        int hits = 0;
        for (String kw : keywords) {
            if (lower.contains(kw.toLowerCase(Locale.ROOT))) hits++;
        }
        boolean hasMeaningfulLogic = code.length() >= problem.getStarterCode().length() + 15
                && !code.contains("TODO")
                && (code.contains("for") || code.contains("while") || code.contains("if") || code.contains("Map") || code.contains("Set") || code.contains("dp"));

        double passRatio;
        if (keywords.isEmpty()) {
            passRatio = hasMeaningfulLogic ? 1.0 : 0.4;
        } else {
            double kwRatio = (double) hits / keywords.size();
            passRatio = hasMeaningfulLogic ? Math.min(1.0, kwRatio + 0.35) : kwRatio * 0.6;
        }

        int passed = (int) Math.round(total * passRatio);
        passed = Math.min(total, Math.max(0, passed));
        if (hasMeaningfulLogic && hits >= Math.max(1, keywords.size() - 1)) {
            passed = total;
        }

        List<CodingSubmissionDto.TestCaseResult> results = new ArrayList<>();
        for (int i = 0; i < total; i++) {
            CodingSubmissionDto.TestCaseResult tc = i < testCases.size()
                    ? testCases.get(i)
                    : new CodingSubmissionDto.TestCaseResult(i + 1, false, customInput == null ? "" : customInput, "Expected", "Actual");
            boolean ok = i < passed;
            results.add(new CodingSubmissionDto.TestCaseResult(
                    i + 1,
                    ok,
                    !fullSuite && customInput != null && !customInput.isBlank() ? customInput : tc.inputPreview(),
                    tc.expectedOutput(),
                    ok ? tc.expectedOutput() : "Mismatch (review logic/edge cases)"
            ));
        }

        String status = (passed == total) ? "ACCEPTED" : (passed > 0 ? "WRONG_ANSWER" : "WRONG_ANSWER");
        int runtime = 12 + (Math.abs(code.hashCode()) % 38);
        int memory = 40100 + (Math.abs(code.hashCode()) % 4200);

        String output = (status.equals("ACCEPTED")
                ? "[MOCK_SANDBOX] All " + total + " test cases passed using static structural simulation!\n"
                : "[MOCK_SANDBOX] Passed " + passed + " / " + total + " simulated test cases.\nHint: " + problem.getSolutionHints() + "\n")
                + "Note: Arbitrary code is never executed inside the Spring Boot server. Connect a sandboxed Judge0/container runner for live JVM execution.";

        return new EvaluationResult(status, passed, total, output, runtime, memory, results);
    }

    private CodingProblemDto toProblemDto(CodingProblem p, boolean solved) {
        return new CodingProblemDto(
                p.getId(), p.getTitle(), p.getSlug(), p.getDifficulty(), p.getCategory(),
                p.getDescription(), p.getConstraintsText(), parseExamples(p.getExamplesJson()),
                p.getStarterCode(), p.getSolutionHints(), parseTestCases(p.getTestCasesJson()).size(),
                solved, p.getCreatedAt()
        );
    }

    private List<CodingProblemDto.ExampleCase> parseExamples(String json) {
        if (json == null || json.isBlank()) return List.of();
        try {
            JsonNode arr = objectMapper.readTree(json);
            List<CodingProblemDto.ExampleCase> list = new ArrayList<>();
            if (arr.isArray()) {
                for (JsonNode n : arr) {
                    list.add(new CodingProblemDto.ExampleCase(
                            n.path("input").asText(""),
                            n.path("output").asText(""),
                            n.path("explanation").asText("")
                    ));
                }
            }
            return list;
        } catch (Exception e) {
            return List.of();
        }
    }

    private List<CodingSubmissionDto.TestCaseResult> parseTestCases(String json) {
        if (json == null || json.isBlank()) return List.of();
        try {
            JsonNode arr = objectMapper.readTree(json);
            List<CodingSubmissionDto.TestCaseResult> list = new ArrayList<>();
            int idx = 1;
            if (arr.isArray()) {
                for (JsonNode n : arr) {
                    list.add(new CodingSubmissionDto.TestCaseResult(
                            idx++,
                            false,
                            n.path("input").asText(""),
                            n.path("expected").asText(""),
                            ""
                    ));
                }
            }
            return list;
        } catch (Exception e) {
            return List.of();
        }
    }
}
