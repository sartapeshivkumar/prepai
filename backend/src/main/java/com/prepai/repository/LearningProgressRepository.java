package com.prepai.repository;

import com.prepai.entity.LearningProgress;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface LearningProgressRepository extends JpaRepository<LearningProgress, Long> {
    List<LearningProgress> findByRoadmapIdOrderByDayNumberAsc(Long roadmapId);
    Optional<LearningProgress> findByIdAndRoadmapUserId(Long id, Long userId);
}
