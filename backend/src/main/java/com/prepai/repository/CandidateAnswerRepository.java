package com.prepai.repository;

import com.prepai.entity.CandidateAnswer;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface CandidateAnswerRepository extends JpaRepository<CandidateAnswer, Long> {
    Optional<CandidateAnswer> findByQuestionIdAndUserId(Long questionId, Long userId);
    List<CandidateAnswer> findByUserIdOrderBySubmittedAtDesc(Long userId);
    List<CandidateAnswer> findByUserIdAndInputModeOrderBySubmittedAtDesc(Long userId, String inputMode);
}
