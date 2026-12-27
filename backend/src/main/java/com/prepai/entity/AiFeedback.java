package com.prepai.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "ai_feedback")
public class AiFeedback {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "candidate_answer_id", nullable = false, unique = true)
    private CandidateAnswer candidateAnswer;

    @Column(nullable = false)
    private double score;

    @Column(columnDefinition = "TEXT")
    private String strengths;

    @Column(columnDefinition = "TEXT")
    private String weaknesses;

    @Column(name = "improvement_suggestions", columnDefinition = "TEXT")
    private String improvementSuggestions;

    @Column(name = "ideal_answer", columnDefinition = "TEXT")
    private String idealAnswer;

    @Column(name = "grammar_feedback", columnDefinition = "TEXT")
    private String grammarFeedback;

    @Column(name = "fluency_score")
    private Double fluencyScore;

    @Column(name = "structure_score")
    private Double structureScore;

    @Column(name = "ai_mode", nullable = false, length = 20)
    private String aiMode = "MOCK";

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    public AiFeedback() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public CandidateAnswer getCandidateAnswer() { return candidateAnswer; }
    public void setCandidateAnswer(CandidateAnswer candidateAnswer) { this.candidateAnswer = candidateAnswer; }
    public double getScore() { return score; }
    public void setScore(double score) { this.score = score; }
    public String getStrengths() { return strengths; }
    public void setStrengths(String strengths) { this.strengths = strengths; }
    public String getWeaknesses() { return weaknesses; }
    public void setWeaknesses(String weaknesses) { this.weaknesses = weaknesses; }
    public String getImprovementSuggestions() { return improvementSuggestions; }
    public void setImprovementSuggestions(String improvementSuggestions) { this.improvementSuggestions = improvementSuggestions; }
    public String getIdealAnswer() { return idealAnswer; }
    public void setIdealAnswer(String idealAnswer) { this.idealAnswer = idealAnswer; }
    public String getGrammarFeedback() { return grammarFeedback; }
    public void setGrammarFeedback(String grammarFeedback) { this.grammarFeedback = grammarFeedback; }
    public Double getFluencyScore() { return fluencyScore; }
    public void setFluencyScore(Double fluencyScore) { this.fluencyScore = fluencyScore; }
    public Double getStructureScore() { return structureScore; }
    public void setStructureScore(Double structureScore) { this.structureScore = structureScore; }
    public String getAiMode() { return aiMode; }
    public void setAiMode(String aiMode) { this.aiMode = aiMode; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
