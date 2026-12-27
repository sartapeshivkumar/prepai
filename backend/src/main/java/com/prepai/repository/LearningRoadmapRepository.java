package com.prepai.repository;

import com.prepai.entity.LearningRoadmap;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface LearningRoadmapRepository extends JpaRepository<LearningRoadmap, Long> {
    List<LearningRoadmap> findByUserIdOrderByCreatedAtDesc(Long userId);
    Optional<LearningRoadmap> findFirstByUserIdAndActiveTrueOrderByCreatedAtDesc(Long userId);
}
