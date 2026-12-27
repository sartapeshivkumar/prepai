package com.prepai.repository;

import com.prepai.entity.AiFeedback;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface AiFeedbackRepository extends JpaRepository<AiFeedback, Long> {
    Optional<AiFeedback> findByCandidateAnswerId(Long candidateAnswerId);
}
