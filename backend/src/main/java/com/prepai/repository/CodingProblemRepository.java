package com.prepai.repository;

import com.prepai.entity.CodingProblem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface CodingProblemRepository extends JpaRepository<CodingProblem, Long> {
    Optional<CodingProblem> findBySlug(String slug);
    List<CodingProblem> findAllByOrderByDifficultyAscTitleAsc();
    List<CodingProblem> findByCategoryIgnoreCase(String category);
    List<CodingProblem> findByDifficultyIgnoreCase(String difficulty);
}
