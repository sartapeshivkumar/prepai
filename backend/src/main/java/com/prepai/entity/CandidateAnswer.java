package com.prepai.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "candidate_answers")
public class CandidateAnswer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "question_id", nullable = false)
    private InterviewQuestion question;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "answer_text", nullable = false, columnDefinition = "TEXT")
    private String answerText;

    @Column(name = "input_mode", nullable = false, length = 20)
    private String inputMode = "TEXT";

    @Column(name = "duration_seconds")
    private Integer durationSeconds;

    @Column(name = "submitted_at", nullable = false, updatable = false)
    private Instant submittedAt = Instant.now();

    @OneToOne(mappedBy = "candidateAnswer", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private AiFeedback aiFeedback;

    public CandidateAnswer() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public InterviewQuestion getQuestion() { return question; }
    public void setQuestion(InterviewQuestion question) { this.question = question; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public String getAnswerText() { return answerText; }
    public void setAnswerText(String answerText) { this.answerText = answerText; }
    public String getInputMode() { return inputMode; }
    public void setInputMode(String inputMode) { this.inputMode = inputMode; }
    public Integer getDurationSeconds() { return durationSeconds; }
    public void setDurationSeconds(Integer durationSeconds) { this.durationSeconds = durationSeconds; }
    public Instant getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(Instant submittedAt) { this.submittedAt = submittedAt; }
    public AiFeedback getAiFeedback() { return aiFeedback; }
    public void setAiFeedback(AiFeedback aiFeedback) { this.aiFeedback = aiFeedback; }
}
