package com.prepai.service;

import com.prepai.dto.communication.EvaluateSpeechRequest;
import com.prepai.entity.AiFeedback;
import com.prepai.entity.CandidateAnswer;
import com.prepai.entity.InterviewQuestion;
import com.prepai.entity.User;
import com.prepai.exception.ResourceNotFoundException;
import com.prepai.repository.AiFeedbackRepository;
import com.prepai.repository.CandidateAnswerRepository;
import com.prepai.repository.InterviewQuestionRepository;
import com.prepai.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class CommunicationService {

    private static final List<String> HR_PROMPTS = List.of(
            "Tell me about yourself and highlight a project you are most proud of.",
            "Describe a situation where you had to resolve a conflict or disagreement in a team.",
            "Tell me about a time you faced a tight deadline and how you prioritized your tasks.",
            "What motivates you to pursue a career in software engineering, and why this role?",
            "Describe a failure or mistake in a project and what you learned from it.",
            "Where do you see yourself growing technically over the next two years?"
    );

    private static final List<String> FILLER_WORDS = List.of("um", "uh", "like", "you know", "basically", "actually", "literally", "sort of", "kind of");

    private final InterviewQuestionRepository questionRepository;
    private final CandidateAnswerRepository answerRepository;
    private final AiFeedbackRepository feedbackRepository;
    private final UserRepository userRepository;
    private final AiProviderService aiProviderService;

    public CommunicationService(InterviewQuestionRepository questionRepository,
                                CandidateAnswerRepository answerRepository,
                                AiFeedbackRepository feedbackRepository,
                                UserRepository userRepository,
                                AiProviderService aiProviderService) {
        this.questionRepository = questionRepository;
        this.answerRepository = answerRepository;
        this.feedbackRepository = feedbackRepository;
        this.userRepository = userRepository;
        this.aiProviderService = aiProviderService;
    }

    public List<String> getPrompts() {
        return HR_PROMPTS;
    }

    @Transactional
    public EvaluateSpeechRequest.CommunicationEvaluationDto evaluate(Long userId, EvaluateSpeechRequest req) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        String transcript = req.transcript().trim();
        String lower = transcript.toLowerCase(Locale.ROOT);
        String[] words = transcript.split("\\s+");
        int wordCount = words.length;

        List<String> detectedFillers = new ArrayList<>();
        int fillerCount = 0;
        for (String filler : FILLER_WORDS) {
            Matcher m = Pattern.compile("\\b" + Pattern.quote(filler) + "\\b").matcher(lower);
            int c = 0;
            while (m.find()) c++;
            if (c > 0) {
                fillerCount += c;
                detectedFillers.add(filler + " (" + c + "x)");
            }
        }

        List<String> starComponents = new ArrayList<>();
        if (containsAny(lower, "situation", "context", "during", "when i was", "project", "semester", "internship")) {
            starComponents.add("Situation");
        }
        if (containsAny(lower, "task", "goal", "responsibility", "challenge", "needed to", "assigned")) {
            starComponents.add("Task");
        }
        if (containsAny(lower, "action", "i built", "i implemented", "i coordinated", "i refactored", "i discussed", "steps", "decided")) {
            starComponents.add("Action");
        }
        if (containsAny(lower, "result", "outcome", "improved", "reduced", "learned", "delivered", "achieved", "percent", "%")) {
            starComponents.add("Result");
        }

        Double wpm = null;
        if (req.durationSeconds() != null && req.durationSeconds() >= 5) {
            wpm = Math.round((wordCount / (req.durationSeconds() / 60.0)) * 10.0) / 10.0;
        }

        double structureScore = Math.min(10.0, Math.round((4.0 + starComponents.size() * 1.4) * 10.0) / 10.0);
        double relevanceScore = Math.min(10.0, Math.round(((wordCount >= 40 ? 7.8 : (wordCount >= 20 ? 6.4 : 4.8)) + (starComponents.size() * 0.45)) * 10.0) / 10.0);
        double fillerPenalty = Math.min(3.0, fillerCount * 0.45);
        double paceBonus = (wpm != null && wpm >= 110 && wpm <= 165) ? 0.6 : 0.0;
        double fluencyIndicator = Math.max(3.5, Math.min(10.0, Math.round((8.0 - fillerPenalty + paceBonus) * 10.0) / 10.0));
        double overall = Math.round(((structureScore * 0.35) + (relevanceScore * 0.35) + (fluencyIndicator * 0.30)) * 10.0) / 10.0;

        List<String> grammarSuggestions = new ArrayList<>();
        if (transcript.length() > 0 && !Character.isUpperCase(transcript.charAt(0))) {
            grammarSuggestions.add("Capitalize the opening sentence and break long spoken clauses into shorter sentences.");
        }
        if (wordCount > 25 && !transcript.contains(".") && !transcript.contains(",")) {
            grammarSuggestions.add("Add pauses and punctuation between key ideas so listeners can follow your transitions.");
        }
        if (fillerCount > 2) {
            grammarSuggestions.add("Replace filler words (" + String.join(", ", detectedFillers) + ") with a brief 1-second silent pause.");
        }
        if (grammarSuggestions.isEmpty()) {
            grammarSuggestions.add("Clean phrasing! Continue keeping sentences direct and active-voiced.");
        }

        List<String> vocabSuggestions = new ArrayList<>();
        if (lower.contains("did ") || lower.contains("made ")) {
            vocabSuggestions.add("Upgrade generic verbs like 'did' or 'made' to stronger engineering verbs: 'engineered', 'architected', 'delivered', 'streamlined'.");
        }
        if (lower.contains("good") || lower.contains("very ")) {
            vocabSuggestions.add("Replace vague qualifiers ('very', 'good') with measurable impact (e.g., 'cut latency by 28%', 'zero critical regressions').");
        }
        if (vocabSuggestions.isEmpty()) {
            vocabSuggestions.add("Use domain-specific terms naturally and finish with one memorable takeaway or metric.");
        }

        String improved = "Here is a crisp STAR-framed rewrite: \"In a recent project (Situation), my goal was to address " +
                req.questionText().replace("?", "") + " (Task). I broke the problem down into measurable milestones, collaborated openly with teammates, and implemented a clean, testable solution (Action). As a result, we delivered on schedule with improved reliability and clear takeaways I still apply today (Result).\"";

        // Persist communication practice attempt cleanly using existing normalized tables
        InterviewQuestion q = new InterviewQuestion();
        q.setSession(null);
        q.setTechnology("Communication");
        q.setRoleName("General");
        q.setDifficulty("Intermediate");
        q.setInterviewType("HR");
        q.setQuestionText(req.questionText());
        q.setSampleAnswer(improved);
        q.setBankQuestion(false);
        q = questionRepository.save(q);

        CandidateAnswer ans = new CandidateAnswer();
        ans.setQuestion(q);
        ans.setUser(user);
        ans.setAnswerText(transcript);
        ans.setInputMode("SPEECH");
        ans.setDurationSeconds(req.durationSeconds());
        ans = answerRepository.save(ans);

        AiFeedback fb = new AiFeedback();
        fb.setCandidateAnswer(ans);
        fb.setScore(overall);
        fb.setStrengths("STAR components detected: " + (starComponents.isEmpty() ? "None yet" : String.join(", ", starComponents)));
        fb.setWeaknesses(fillerCount > 0 ? "Detected " + fillerCount + " filler phrase(s)." : "Minimal filler words detected.");
        fb.setImprovementSuggestions(String.join("||", grammarSuggestions));
        fb.setIdealAnswer(improved);
        fb.setGrammarFeedback(String.join(" ", grammarSuggestions));
        fb.setFluencyScore(fluencyIndicator);
        fb.setStructureScore(structureScore);
        fb.setAiMode(aiProviderService.getActiveMode());
        feedbackRepository.save(fb);

        return new EvaluateSpeechRequest.CommunicationEvaluationDto(
                ans.getId(),
                req.questionText(),
                transcript,
                overall,
                structureScore,
                relevanceScore,
                fluencyIndicator,
                wordCount,
                fillerCount,
                detectedFillers,
                wpm,
                starComponents,
                grammarSuggestions,
                vocabSuggestions,
                improved,
                "Note: PrepAI analyzes text structure, relevance, pacing, and filler words only. It does not measure or infer emotions or personality traits from voice.",
                aiProviderService.getActiveMode()
        );
    }

    private boolean containsAny(String text, String... phrases) {
        for (String p : phrases) {
            if (text.contains(p)) return true;
        }
        return false;
    }
}
