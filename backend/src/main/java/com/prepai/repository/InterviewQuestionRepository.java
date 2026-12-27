package com.prepai.repository;

import com.prepai.entity.InterviewQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface InterviewQuestionRepository extends JpaRepository<InterviewQuestion, Long> {
    List<InterviewQuestion> findBySessionIdOrderByQuestionOrderAsc(Long sessionId);
    List<InterviewQuestion> findByBankQuestionTrueOrderByCreatedAtDesc();
    List<InterviewQuestion> findByBankQuestionTrueAndTechnologyIgnoreCase(String technology);
    long countByBankQuestionTrue();
}
