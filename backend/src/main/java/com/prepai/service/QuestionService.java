package com.prepai.service;

import com.prepai.dto.interview.GenerateQuestionsRequest;
import com.prepai.dto.interview.InterviewQuestionDto;
import com.prepai.entity.InterviewQuestion;
import com.prepai.repository.InterviewQuestionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class QuestionService {

    private final InterviewQuestionRepository questionRepository;
    private final AiProviderService aiProviderService;

    public QuestionService(InterviewQuestionRepository questionRepository,
                           AiProviderService aiProviderService) {
        this.questionRepository = questionRepository;
        this.aiProviderService = aiProviderService;
    }

    public List<String> getTechnologies() {
        return aiProviderService.getAvailableTechnologies();
    }

    public List<InterviewQuestionDto> listBankQuestions(String technology, String difficulty, String roleName) {
        List<InterviewQuestion> all = (technology != null && !technology.isBlank() && !"All".equalsIgnoreCase(technology))
                ? questionRepository.findByBankQuestionTrueAndTechnologyIgnoreCase(technology)
                : questionRepository.findByBankQuestionTrueOrderByCreatedAtDesc();

        return all.stream()
                .filter(q -> difficulty == null || difficulty.isBlank() || "All".equalsIgnoreCase(difficulty)
                        || q.getDifficulty().equalsIgnoreCase(difficulty))
                .filter(q -> roleName == null || roleName.isBlank() || "All".equalsIgnoreCase(roleName)
                        || q.getRoleName() == null
                        || q.getRoleName().toLowerCase(Locale.ROOT).contains(roleName.toLowerCase(Locale.ROOT)))
                .map(this::toDto)
                .toList();
    }

    @Transactional
    public List<InterviewQuestionDto> generateAndSave(GenerateQuestionsRequest req) {
        String role = req.roleName() == null || req.roleName().isBlank() ? "Software Engineer" : req.roleName();
        String exp = req.experienceLevel() == null || req.experienceLevel().isBlank() ? "Fresher" : req.experienceLevel();
        String diff = req.difficulty() == null || req.difficulty().isBlank() ? "Intermediate" : req.difficulty();

        List<AiProviderService.GeneratedQuestion> generated = aiProviderService.generateQuestions(
                role, exp, diff, "Technical", req.technology(), req.count()
        );

        List<InterviewQuestion> saved = new ArrayList<>();
        int order = 1;
        for (AiProviderService.GeneratedQuestion g : generated) {
            InterviewQuestion q = new InterviewQuestion();
            q.setSession(null);
            q.setQuestionOrder(order++);
            q.setTechnology(g.technology());
            q.setRoleName(role);
            q.setExperienceLevel(exp);
            q.setDifficulty(g.difficulty());
            q.setInterviewType(g.interviewType());
            q.setQuestionText(g.questionText());
            q.setSampleAnswer(g.sampleAnswer());
            q.setExplanation(g.explanation());
            q.setBankQuestion(true);
            saved.add(questionRepository.save(q));
        }
        return saved.stream().map(this::toDto).toList();
    }

    public InterviewQuestionDto toDto(InterviewQuestion q) {
        return new InterviewQuestionDto(
                q.getId(),
                q.getQuestionOrder(),
                q.getTechnology(),
                q.getRoleName(),
                q.getExperienceLevel(),
                q.getDifficulty(),
                q.getInterviewType(),
                q.getQuestionText(),
                q.getSampleAnswer(),
                q.getExplanation(),
                q.isBankQuestion(),
                null
        );
    }
}
