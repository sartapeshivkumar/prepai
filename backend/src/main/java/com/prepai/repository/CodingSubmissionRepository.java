package com.prepai.repository;

import com.prepai.entity.CodingSubmission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface CodingSubmissionRepository extends JpaRepository<CodingSubmission, Long> {
    List<CodingSubmission> findByUserIdOrderBySubmittedAtDesc(Long userId);
    List<CodingSubmission> findByUserIdAndProblemIdOrderBySubmittedAtDesc(Long userId, Long problemId);
    @Query("SELECT COUNT(DISTINCT s.problem.id) FROM CodingSubmission s WHERE s.user.id = :userId AND s.status = 'ACCEPTED'")
    long countDistinctSolvedByUserId(@Param("userId") Long userId);
    long countByStatus(String status);
}
