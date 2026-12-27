package com.prepai.service;

import com.prepai.dto.interview.*;
import com.prepai.entity.*;
import com.prepai.exception.ResourceNotFoundException;
import com.prepai.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

@Service
public class InterviewService {

    private final InterviewSessionRepository sessionRepository;
    private final InterviewQuestionRepository questionRepository;
    private final CandidateAnswerRepository answerRepository;
    private final AiFeedbackRepository feedbackRepository;
    private final JobRoleRepository jobRoleRepository;
    private final UserRepository userRepository;
    private final AiProviderService aiProviderService;

    public InterviewService(InterviewSessionRepository sessionRepository,
                            InterviewQuestionRepository questionRepository,
                            CandidateAnswerRepository answerRepository,
                            AiFeedbackRepository feedbackRepository,
                            JobRoleRepository jobRoleRepository,
                            UserRepository userRepository,
                            AiProviderService aiProviderService) {
        this.sessionRepository = sessionRepository;
        this.questionRepository = questionRepository;
        this.answerRepository = answerRepository;
        this.feedbackRepository = feedbackRepository;
        this.jobRoleRepository = jobRoleRepository;
        this.userRepository = userRepository;
        this.aiProviderService = aiProviderService;
    }

    @Transactional
    public InterviewSessionDto createSession(Long userId, CreateInterviewRequest req) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        JobRole jobRole = jobRoleRepository.findByNameIgnoreCase(req.roleName().trim()).orElse(null);

        InterviewSession session = new InterviewSession();
        session.setUser(user);
        session.setJobRole(jobRole);
        session.setRoleName(req.roleName().trim());
        session.setExperienceLevel(req.experienceLevel().trim());
        session.setDifficulty(req.difficulty().trim());
        session.setInterviewType(req.interviewType().trim());
        session.setTotalQuestions(req.questionCount());
        session.setAnsweredQuestions(0);
        session.setStatus("IN_PROGRESS");
        session.setAiMode(aiProviderService.getActiveMode());
        session = sessionRepository.save(session);

        List<AiProviderService.GeneratedQuestion> generated = aiProviderService.generateQuestions(
                req.roleName(), req.experienceLevel(), req.difficulty(), req.interviewType(), null, req.questionCount()
        );

        int order = 1;
        for (AiProviderService.GeneratedQuestion g : generated) {
            InterviewQuestion q = new InterviewQuestion();
            q.setSession(session);
            q.setQuestionOrder(order++);
            q.setTechnology(g.technology());
            q.setRoleName(req.roleName());
            q.setExperienceLevel(req.experienceLevel());
            q.setDifficulty(g.difficulty());
            q.setInterviewType(g.interviewType());
            q.setQuestionText(g.questionText());
            q.setSampleAnswer(g.sampleAnswer());
            q.setExplanation(g.explanation());
            q.setBankQuestion(false);
            session.getQuestions().add(questionRepository.save(q));
        }

        return toSessionDto(session, userId);
    }

    @Transactional(readOnly = true)
    public List<InterviewSessionDto> listUserSessions(Long userId) {
        return sessionRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(s -> toSessionSummaryDto(s))
                .toList();
    }

    @Transactional(readOnly = true)
    public InterviewSessionDto getSession(Long userId, Long sessionId) {
        InterviewSession session = sessionRepository.findByIdAndUserId(sessionId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Interview session not found"));
        return toSessionDto(session, userId);
    }

    @Transactional
    public AnswerEvaluationDto submitAnswer(Long userId, Long sessionId, Long questionId, SubmitAnswerRequest req) {
        InterviewSession session = sessionRepository.findByIdAndUserId(sessionId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Interview session not found"));
        InterviewQuestion question = questionRepository.findById(questionId)
                .orElseThrow(() -> new ResourceNotFoundException("Question not found"));
        if (question.getSession() == null || !question.getSession().getId().equals(session.getId())) {
            throw new ResourceNotFoundException("Question does not belong to this interview session");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        CandidateAnswer answer = answerRepository.findByQuestionIdAndUserId(questionId, userId)
                .orElseGet(CandidateAnswer::new);
        answer.setQuestion(question);
        answer.setUser(user);
        answer.setAnswerText(req.answerText().trim());
        answer.setInputMode(req.inputMode() == null || req.inputMode().isBlank() ? "TEXT" : req.inputMode().toUpperCase(Locale.ROOT));
        answer.setDurationSeconds(req.durationSeconds());
        answer = answerRepository.save(answer);

        AiProviderService.EvaluatedAnswer eval = aiProviderService.evaluateAnswer(
                question.getQuestionText(), question.getSampleAnswer(), answer.getAnswerText(), question.getInterviewType()
        );

        AiFeedback feedback = feedbackRepository.findByCandidateAnswerId(answer.getId())
                .orElseGet(AiFeedback::new);
        feedback.setCandidateAnswer(answer);
        feedback.setScore(eval.score());
        feedback.setStrengths(String.join("||", eval.strengths()));
        feedback.setWeaknesses(String.join("||", eval.weaknesses()));
        feedback.setImprovementSuggestions(String.join("||", eval.improvementSuggestions()));
        feedback.setIdealAnswer(eval.idealAnswer());
        feedback.setGrammarFeedback(eval.grammarFeedback());
        feedback.setFluencyScore(eval.fluencyScore());
        feedback.setStructureScore(eval.structureScore());
        feedback.setAiMode(eval.aiMode());
        feedback = feedbackRepository.save(feedback);

        // Recalculate session progress & average score
        List<InterviewQuestion> questions = questionRepository.findBySessionIdOrderByQuestionOrderAsc(session.getId());
        int answered = 0;
        double sum = 0.0;
        for (InterviewQuestion q : questions) {
            Optional<CandidateAnswer> a = answerRepository.findByQuestionIdAndUserId(q.getId(), userId);
            if (a.isPresent()) {
                Optional<AiFeedback> f = feedbackRepository.findByCandidateAnswerId(a.get().getId());
                if (f.isPresent()) {
                    answered++;
                    sum += f.get().getScore();
                }
            }
        }
        session.setAnsweredQuestions(answered);
        session.setAverageScore(answered > 0 ? Math.round((sum / answered) * 10.0) / 10.0 : null);
        if (answered >= session.getTotalQuestions()) {
            session.setStatus("COMPLETED");
            session.setCompletedAt(Instant.now());
            double avg = session.getAverageScore() == null ? 0.0 : session.getAverageScore();
            session.setSummaryFeedback(avg >= 8.0
                    ? "Excellent performance! Your answers showed strong conceptual depth and structured communication."
                    : avg >= 6.0
                    ? "Solid foundation. Focus on tightening technical examples, trade-offs, and measurable impact to reach interview-ready mastery."
                    : "Good practice run. Review the ideal answers below, revise core fundamentals, and retry with a focused learning roadmap.");
        }
        sessionRepository.save(session);

        return toEvalDto(answer, feedback);
    }

    @Transactional
    public void deleteSession(Long userId, Long sessionId) {
        InterviewSession session = sessionRepository.findByIdAndUserId(sessionId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Interview session not found"));
        sessionRepository.delete(session);
    }

    private InterviewSessionDto toSessionSummaryDto(InterviewSession s) {
        return new InterviewSessionDto(
                s.getId(), s.getRoleName(), s.getExperienceLevel(), s.getDifficulty(),
                s.getInterviewType(), s.getTotalQuestions(), s.getAnsweredQuestions(),
                s.getAverageScore(), s.getStatus(), s.getSummaryFeedback(), s.getAiMode(),
                s.getCreatedAt(), s.getCompletedAt(), List.of()
        );
    }

    private InterviewSessionDto toSessionDto(InterviewSession s, Long userId) {
        List<InterviewQuestion> questions = questionRepository.findBySessionIdOrderByQuestionOrderAsc(s.getId());
        List<InterviewQuestionDto> qDtos = new ArrayList<>();
        for (InterviewQuestion q : questions) {
            AnswerEvaluationDto evalDto = answerRepository.findByQuestionIdAndUserId(q.getId(), userId)
                    .flatMap(a -> feedbackRepository.findByCandidateAnswerId(a.getId()).map(f -> toEvalDto(a, f)))
                    .orElse(null);
            qDtos.add(new InterviewQuestionDto(
                    q.getId(), q.getQuestionOrder(), q.getTechnology(), q.getRoleName(),
                    q.getExperienceLevel(), q.getDifficulty(), q.getInterviewType(),
                    q.getQuestionText(), q.getSampleAnswer(), q.getExplanation(),
                    q.isBankQuestion(), evalDto
            ));
        }
        return new InterviewSessionDto(
                s.getId(), s.getRoleName(), s.getExperienceLevel(), s.getDifficulty(),
                s.getInterviewType(), s.getTotalQuestions(), s.getAnsweredQuestions(),
                s.getAverageScore(), s.getStatus(), s.getSummaryFeedback(), s.getAiMode(),
                s.getCreatedAt(), s.getCompletedAt(), qDtos
        );
    }

    private AnswerEvaluationDto toEvalDto(CandidateAnswer a, AiFeedback f) {
        return new AnswerEvaluationDto(
                a.getId(),
                a.getQuestion().getId(),
                a.getAnswerText(),
                f.getScore(),
                splitLines(f.getStrengths()),
                splitLines(f.getWeaknesses()),
                splitLines(f.getImprovementSuggestions()),
                f.getIdealAnswer(),
                f.getGrammarFeedback(),
                f.getFluencyScore(),
                f.getStructureScore(),
                f.getAiMode()
        );
    }

    private List<String> splitLines(String s) {
        if (s == null || s.isBlank()) return List.of();
        return Arrays.stream(s.split("\\|\\|"))
                .map(String::trim)
                .filter(item -> !item.isEmpty())
                .toList();
    }
}
