package com.prepai.service;

import com.prepai.dto.admin.AdminStatsDto;
import com.prepai.dto.coding.CreateCodingProblemRequest;
import com.prepai.dto.interview.InterviewQuestionDto;
import com.prepai.entity.*;
import com.prepai.exception.BadRequestException;
import com.prepai.exception.ResourceNotFoundException;
import com.prepai.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class AdminService {

    private final UserRepository userRepository;
    private final InterviewSessionRepository sessionRepository;
    private final InterviewQuestionRepository questionRepository;
    private final CodingProblemRepository codingProblemRepository;
    private final CodingSubmissionRepository codingSubmissionRepository;
    private final ResumeRepository resumeRepository;

    public AdminService(UserRepository userRepository,
                        InterviewSessionRepository sessionRepository,
                        InterviewQuestionRepository questionRepository,
                        CodingProblemRepository codingProblemRepository,
                        CodingSubmissionRepository codingSubmissionRepository,
                        ResumeRepository resumeRepository) {
        this.userRepository = userRepository;
        this.sessionRepository = sessionRepository;
        this.questionRepository = questionRepository;
        this.codingProblemRepository = codingProblemRepository;
        this.codingSubmissionRepository = codingSubmissionRepository;
        this.resumeRepository = resumeRepository;
    }

    @Transactional(readOnly = true)
    public AdminStatsDto getPlatformStats() {
        List<InterviewSession> allSessions = sessionRepository.findAll();
        long completed = allSessions.stream().filter(s -> "COMPLETED".equals(s.getStatus())).count();
        double avgScore = allSessions.stream()
                .filter(s -> s.getAverageScore() != null)
                .mapToDouble(InterviewSession::getAverageScore)
                .average().orElse(0.0);

        Map<String, Long> byRole = new LinkedHashMap<>();
        for (InterviewSession s : allSessions) {
            byRole.merge(s.getRoleName(), 1L, Long::sum);
        }

        List<CodingSubmission> allSubs = codingSubmissionRepository.findAll();
        Map<String, Long> byStatus = new LinkedHashMap<>();
        for (CodingSubmission s : allSubs) {
            byStatus.merge(s.getStatus(), 1L, Long::sum);
        }

        return new AdminStatsDto(
                userRepository.count(),
                userRepository.countByActiveTrue(),
                allSessions.size(),
                completed,
                Math.round(avgScore * 10.0) / 10.0,
                questionRepository.countByBankQuestionTrue(),
                codingProblemRepository.count(),
                allSubs.size(),
                codingSubmissionRepository.countByStatus("ACCEPTED"),
                resumeRepository.count(),
                byRole.entrySet().stream().map(e -> new AdminStatsDto.RoleBreakdown(e.getKey(), e.getValue())).toList(),
                byStatus.entrySet().stream().map(e -> new AdminStatsDto.DifficultyBreakdown(e.getKey(), e.getValue())).toList()
        );
    }

    @Transactional(readOnly = true)
    public List<AdminStatsDto.AdminUserDto> listUsers() {
        return userRepository.findAll().stream()
                .map(u -> new AdminStatsDto.AdminUserDto(
                        u.getId(),
                        u.getFullName(),
                        u.getEmail(),
                        u.getRole().name(),
                        u.isActive(),
                        sessionRepository.countByUserIdAndStatus(u.getId(), "COMPLETED"),
                        codingSubmissionRepository.countDistinctSolvedByUserId(u.getId()),
                        u.getCreatedAt()
                )).toList();
    }

    @Transactional
    public AdminStatsDto.AdminUserDto updateUser(Long userId, AdminStatsDto.UpdateUserRequest req) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (req.role() != null && !req.role().isBlank()) {
            try {
                user.setRole(Role.valueOf(req.role().trim().toUpperCase(Locale.ROOT)));
            } catch (IllegalArgumentException e) {
                throw new BadRequestException("Invalid role. Allowed: STUDENT, ADMIN");
            }
        }
        if (req.active() != null) {
            user.setActive(req.active());
        }
        user = userRepository.save(user);
        return new AdminStatsDto.AdminUserDto(
                user.getId(), user.getFullName(), user.getEmail(), user.getRole().name(), user.isActive(),
                sessionRepository.countByUserIdAndStatus(user.getId(), "COMPLETED"),
                codingSubmissionRepository.countDistinctSolvedByUserId(user.getId()),
                user.getCreatedAt()
        );
    }

    @Transactional
    public InterviewQuestionDto createBankQuestion(AdminStatsDto.CreateQuestionBankRequest req) {
        InterviewQuestion q = new InterviewQuestion();
        q.setTechnology(req.technology().trim());
        q.setRoleName(req.roleName() == null ? "Software Engineer" : req.roleName().trim());
        q.setExperienceLevel(req.experienceLevel() == null ? "Fresher" : req.experienceLevel().trim());
        q.setDifficulty(req.difficulty().trim());
        q.setInterviewType(req.interviewType().trim());
        q.setQuestionText(req.questionText().trim());
        q.setSampleAnswer(req.sampleAnswer());
        q.setExplanation(req.explanation());
        q.setBankQuestion(true);
        q = questionRepository.save(q);
        return new InterviewQuestionDto(
                q.getId(), q.getQuestionOrder(), q.getTechnology(), q.getRoleName(),
                q.getExperienceLevel(), q.getDifficulty(), q.getInterviewType(),
                q.getQuestionText(), q.getSampleAnswer(), q.getExplanation(), true, null
        );
    }

    @Transactional
    public void deleteBankQuestion(Long questionId) {
        InterviewQuestion q = questionRepository.findById(questionId)
                .orElseThrow(() -> new ResourceNotFoundException("Question not found"));
        questionRepository.delete(q);
    }

    @Transactional
    public CodingProblem createCodingProblem(CreateCodingProblemRequest req) {
        String slug = req.title().toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-|-$", "");
        if (codingProblemRepository.findBySlug(slug).isPresent()) {
            slug = slug + "-" + System.currentTimeMillis() % 10000;
        }
        CodingProblem p = new CodingProblem();
        p.setTitle(req.title().trim());
        p.setSlug(slug);
        p.setDifficulty(req.difficulty().trim());
        p.setCategory(req.category().trim());
        p.setDescription(req.description().trim());
        p.setConstraintsText(req.constraintsText());
        p.setExamplesJson(req.examplesJson() == null || req.examplesJson().isBlank() ? "[]" : req.examplesJson());
        p.setStarterCode(req.starterCode());
        p.setSolutionHints(req.solutionHints());
        p.setTestCasesJson(req.testCasesJson());
        p.setExpectedKeywords(req.expectedKeywords());
        return codingProblemRepository.save(p);
    }

    @Transactional
    public void deleteCodingProblem(Long problemId) {
        CodingProblem p = codingProblemRepository.findById(problemId)
                .orElseThrow(() -> new ResourceNotFoundException("Coding problem not found"));
        codingProblemRepository.delete(p);
    }
}
